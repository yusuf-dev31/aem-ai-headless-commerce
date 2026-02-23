package com.retailhub.core.models;

import java.util.Optional;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.cq.dam.cfm.ContentElement;
import com.adobe.cq.dam.cfm.ContentFragment;

@Model(
        adaptables = Resource.class,
        resourceType = ProductCardModel.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ProductCardModel {

    public static final String RESOURCE_TYPE = "retailhub/components/productcard";
    private static final String JCR_CONTENT = "/jcr:content";

    @ValueMapValue
    private String productFragmentPath;

    @SlingObject
    private Resource resource;

    private String title;
    private Double price;
    private String aiDescription;
    private String productImage;
    private String approvalStatus;

    @PostConstruct
    private void init() {

        if (productFragmentPath == null || productFragmentPath.isEmpty()) {
            return;
        }

        String normalizedPath = normalizeFragmentPath(productFragmentPath);
        Resource fragmentResource = resource.getResourceResolver().getResource(normalizedPath);
        if (fragmentResource == null) {
            return;
        }

        ContentFragment fragment = fragmentResource.adaptTo(ContentFragment.class);
        if (fragment == null) {
            Resource contentResource = fragmentResource.getChild("jcr:content");
            fragment = contentResource != null ? contentResource.adaptTo(ContentFragment.class) : null;
        }
        if (fragment == null) {
            return;
        }

        title = getStringElement(fragment, "title");
        aiDescription = getStringElement(fragment, "aiDescription");
        approvalStatus = getStringElement(fragment, "approvalStatus");
        productImage = getStringElement(fragment, "productImage");
        price = getNumberElement(fragment, "price");
    }

    private String normalizeFragmentPath(String fragmentPath) {
        String path = fragmentPath.trim();
        int jcrIndex = path.indexOf(JCR_CONTENT);
        if (jcrIndex > 0) {
            path = path.substring(0, jcrIndex);
        }

        return path;
    }

    private String getStringElement(ContentFragment fragment, String name) {
        return Optional.ofNullable(fragment.getElement(name))
                .map(ContentElement::getContent)
                .orElse("");
    }

    private Double getNumberElement(ContentFragment fragment, String name) {
        return Optional.ofNullable(fragment.getElement(name))
                .map(ContentElement::getValue)
                .map(v -> v.getValue(Double.class))
                .orElse(null);
    }

    public String getProductFragmentPath() { return productFragmentPath; }
    public String getTitle() { return title; }
    public Double getPrice() { return price; }
    public String getAiDescription() { return aiDescription; }
    public String getProductImage() { return productImage; }
    public String getApprovalStatus() { return approvalStatus; }
}
