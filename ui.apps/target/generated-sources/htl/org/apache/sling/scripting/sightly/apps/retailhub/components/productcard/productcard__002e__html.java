/*******************************************************************************
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 ******************************************************************************/
package org.apache.sling.scripting.sightly.apps.retailhub.components.productcard;

import java.io.PrintWriter;
import java.util.Collection;
import javax.script.Bindings;

import org.apache.sling.scripting.sightly.render.RenderUnit;
import org.apache.sling.scripting.sightly.render.RenderContext;

public final class productcard__002e__html extends RenderUnit {

    @Override
    protected final void render(PrintWriter out,
                                Bindings bindings,
                                Bindings arguments,
                                RenderContext renderContext) {
// Main Template Body -----------------------------------------------------------------------------

Object _global_model = null;
_global_model = renderContext.call("use", com.retailhub.core.models.ProductCardModel.class.getName(), obj());
out.write("\r\n\r\n");
{
    Object var_testvariable0 = renderContext.getObjectModel().resolveProperty(_global_model, "productFragmentPath");
    if (renderContext.getObjectModel().toBoolean(var_testvariable0)) {
        out.write("<div class=\"product-card\">\r\n    <div class=\"product-card__actions\">\r\n        <i class=\"ri-bookmark-line\"></i>\r\n        <i class=\"ri-heart-line\"></i>\r\n        <i class=\"ri-shopping-cart-2-line\"></i>\r\n    </div>\r\n\r\n    ");
        {
            Object var_testvariable1 = renderContext.getObjectModel().resolveProperty(_global_model, "productImage");
            if (renderContext.getObjectModel().toBoolean(var_testvariable1)) {
                out.write("<div class=\"product-card__media\">\r\n        <img class=\"product-card__image\"");
                {
                    Object var_attrvalue2 = renderContext.call("xss", renderContext.getObjectModel().resolveProperty(_global_model, "productImage"), "uri");
                    {
                        boolean var_shoulddisplayattr5 = ((!"".equals(var_attrvalue2)) && (!((Object)false).equals(var_attrvalue2)));
                        if (var_shoulddisplayattr5) {
                            out.write(" src");
                            {
                                boolean var_istrueattr4 = (var_attrvalue2.equals(true));
                                if (!var_istrueattr4) {
                                    out.write("=\"");
                                    out.write(renderContext.getObjectModel().toString(var_attrvalue2));
                                    out.write("\"");
                                }
                            }
                        }
                    }
                }
                {
                    Object var_attrvalue6 = renderContext.call("xss", renderContext.getObjectModel().resolveProperty(_global_model, "title"), "attribute");
                    {
                        boolean var_shoulddisplayattr9 = ((!"".equals(var_attrvalue6)) && (!((Object)false).equals(var_attrvalue6)));
                        if (var_shoulddisplayattr9) {
                            out.write(" alt");
                            {
                                boolean var_istrueattr8 = (var_attrvalue6.equals(true));
                                if (!var_istrueattr8) {
                                    out.write("=\"");
                                    out.write(renderContext.getObjectModel().toString(var_attrvalue6));
                                    out.write("\"");
                                }
                            }
                        }
                    }
                }
                out.write("/>\r\n    </div>");
            }
        }
        out.write("\r\n\r\n    <div class=\"product-card__body\">\r\n        <h2 class=\"product-card__title\">");
        {
            Object var_10 = renderContext.call("xss", renderContext.getObjectModel().resolveProperty(_global_model, "title"), "text");
            out.write(renderContext.getObjectModel().toString(var_10));
        }
        out.write("</h2>\r\n        <p class=\"product-card__description\">");
        {
            Object var_11 = renderContext.call("xss", renderContext.getObjectModel().resolveProperty(_global_model, "aiDescription"), "text");
            out.write(renderContext.getObjectModel().toString(var_11));
        }
        out.write("</p>\r\n        <p class=\"product-card__price\"><span class=\"product-card__price-label\">Price:</span>");
        {
            String var_12 = (" \u20B9 " + renderContext.getObjectModel().toString(renderContext.call("xss", renderContext.getObjectModel().resolveProperty(_global_model, "price"), "text")));
            out.write(renderContext.getObjectModel().toString(var_12));
        }
        out.write("</p>\r\n    </div>\r\n</div>");
    }
}
out.write("\r\n\r\n");
{
    boolean var_testvariable13 = (!renderContext.getObjectModel().toBoolean(renderContext.getObjectModel().resolveProperty(_global_model, "productFragmentPath")));
    if (var_testvariable13) {
        out.write("\r\n    <p>Select a product fragment to enable AI description.</p>\r\n");
    }
}
out.write("\r\n");


// End Of Main Template Body ----------------------------------------------------------------------
    }



    {
//Sub-Templates Initialization --------------------------------------------------------------------



//End of Sub-Templates Initialization -------------------------------------------------------------
    }

}

