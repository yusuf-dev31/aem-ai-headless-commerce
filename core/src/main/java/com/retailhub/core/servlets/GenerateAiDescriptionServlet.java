package com.retailhub.core.servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.resource.ResourceUtil;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.cq.dam.cfm.ContentElement;
import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.retailhub.core.services.AiService;

@Component(service = Servlet.class, property = {
        "sling.servlet.paths=/bin/retailhub/generate-ai",
        "sling.servlet.methods=" + HttpConstants.METHOD_POST
})
@ServiceDescription("Generate AI description for a Content Fragment")
public class GenerateAiDescriptionServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOG = LoggerFactory.getLogger(GenerateAiDescriptionServlet.class);

    private static final String PARAM_FRAGMENT_PATH = "fragmentPath";
    private static final String PARAM_PROMPT = "prompt";
    private static final String ELEMENT_TITLE = "title";
    private static final String ELEMENT_AI_DESCRIPTION = "aiDescription";
    private static final String JCR_CONTENT = "/jcr:content";

    @Reference
    private AiService aiService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        String fragmentPath = request.getParameter(PARAM_FRAGMENT_PATH);
        String prompt = request.getParameter(PARAM_PROMPT);
        LOG.info("=== AI Description Generation Started ===");
        LOG.info("Fragment path parameter: {}", fragmentPath);
        if (StringUtils.isNotBlank(prompt)) {
            LOG.info("Prompt parameter provided");
        }

        if (StringUtils.isBlank(fragmentPath)) {
            LOG.warn("Missing fragmentPath parameter");
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "Missing fragmentPath parameter");
            return;
        }

        ResourceResolver resolver = request.getResourceResolver();
        LOG.info("Resolver user: {}", resolver.getUserID());
        LOG.info("Attempting to resolve fragment resource from path: {}", fragmentPath);

        Resource fragmentResource = resolveFragmentResource(resolver, fragmentPath);
        if (fragmentResource == null) {
            LOG.error("Content Fragment not found. Provided path: {}", fragmentPath);
            response.sendError(SlingHttpServletResponse.SC_NOT_FOUND, "Content Fragment not found");
            return;
        }

        LOG.info("Fragment resource found at: {}", fragmentResource.getPath());

        ContentFragment fragment = fragmentResource.adaptTo(ContentFragment.class);
        if (fragment == null) {
            Resource contentResource = fragmentResource.getChild("jcr:content");
            fragment = contentResource != null ? contentResource.adaptTo(ContentFragment.class) : null;
        }

        if (fragment == null) {
            LOG.error("Could not adapt resource to ContentFragment. Path: {}", fragmentResource.getPath());
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "Resource is not a Content Fragment");
            return;
        }

        LOG.info("Successfully adapted to ContentFragment");

        ContentElement titleElement = fragment.getElement(ELEMENT_TITLE);
        if (titleElement == null) {
            LOG.error("Title element '{}' not found in fragment", ELEMENT_TITLE);
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "Content Fragment title element is missing");
            return;
        }

        String title = titleElement.getContent();
        LOG.info("Content Fragment title: '{}'", title);

        if (StringUtils.isBlank(title)) {
            LOG.warn("Content Fragment title is blank");
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "Content Fragment title is missing");
            return;
        }

        LOG.info("Calling AI service to generate description for: {}", title);
        String description = aiService.generateDescription(title, prompt);
        LOG.info("AI service returned description: {}", description);

        ContentElement aiDescriptionElement = fragment.getElement(ELEMENT_AI_DESCRIPTION);
        if (aiDescriptionElement == null) {
            LOG.error("aiDescription element '{}' not found in fragment", ELEMENT_AI_DESCRIPTION);
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "aiDescription element is missing");
            return;
        }

        try {
            aiDescriptionElement.setContent(description, "text/plain");
            resolver.commit();
            LOG.info("Successfully updated aiDescription for fragment: {}", fragmentPath);
        } catch (ContentFragmentException e) {
            LOG.error("Failed to update AI description element for fragment {}", fragmentPath, e);
            response.sendError(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update AI description");
            return;
        } catch (PersistenceException e) {
            LOG.error("Failed to commit changes for fragment {}", fragmentPath, e);
            response.sendError(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to save changes");
            return;
        } catch (RuntimeException e) {
            LOG.error("Failed to set AI description for fragment {}", fragmentPath, e);
            response.sendError(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update AI description");
            return;
        }

        response.setContentType("text/plain");
        response.getWriter().write(description);
    }

    private Resource resolveFragmentResource(ResourceResolver resolver, String fragmentPath) {
        String trimmed = fragmentPath == null ? "" : fragmentPath.trim();
        if (trimmed.isEmpty()) {
            LOG.warn("Fragment path is empty");
            return null;
        }

        String normalizedInput = normalizeFragmentPath(trimmed);
        String normalized = ResourceUtil.normalize(normalizedInput);
        if (normalized == null) {
            LOG.warn("Fragment path normalization failed for: {}", trimmed);
            return null;
        }

        List<String> candidates = new ArrayList<>();
        candidates.add(normalized);

        if (!normalized.startsWith("/")) {
            candidates.add("/" + normalized);
        }

        int dataMasterIndex = normalized.indexOf("/jcr:content/data/master");
        if (dataMasterIndex > 0) {
            candidates.add(normalized.substring(0, dataMasterIndex));
        }

        LOG.info("Attempting to resolve fragment from {} candidate paths:", candidates.size());
        for (String candidate : candidates) {
            LOG.info("  Checking candidate: {}", candidate);
            Resource resource = resolver.getResource(candidate);
            if (resource != null) {
                LOG.info("  ✓ Found resource at: {}", candidate);
                return resource;
            }

            Resource resolved = resolver.resolve(candidate);
            if (!ResourceUtil.isNonExistingResource(resolved)) {
                LOG.info("  ✓ Resolved resource at: {}", resolved.getPath());
                return resolved;
            }

            LOG.warn("  ✗ Resource not found at: {}", candidate);
        }

        LOG.error("Fragment resource not found in any candidate path");
        return null;
    }

    private String normalizeFragmentPath(String fragmentPath) {
        String path = fragmentPath.trim();
        int jcrIndex = path.indexOf(JCR_CONTENT);
        if (jcrIndex > 0) {
            path = path.substring(0, jcrIndex);
        }

        return path;
    }

    private String getElementValue(Resource dataMaster, String elementName) {
        Resource element = dataMaster.getChild(elementName);
        if (element == null) {
            return "";
        }

        ValueMap values = element.getValueMap();
        String value = values.get("value", String.class);
        if (value == null) {
            value = values.get("text", String.class);
        }

        return value == null ? "" : value;
    }
}
