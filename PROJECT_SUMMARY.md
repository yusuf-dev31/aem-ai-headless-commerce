# Retail Hub AEM - Project Summary

This project implements a retail product experience in AEM 6.5 with Content Fragments (CF), Sling Models, and GraphQL headless delivery. It includes server-side rendering of product data, AI-assisted description generation, and a persisted-query GraphQL endpoint for headless consumption.

## Key Features

- **Product Card Component**
  - HTL component that renders a product card using a Sling Model.
  - Reads fields from a selected Content Fragment: `title`, `price`, `aiDescription`, and `productImage`.
  - Resource type: `retailhub/components/productcard`.

- **Sling Model (AEM 6.5)**
  - Model adapts from `Resource`.
  - Reads `productFragmentPath` from component properties.
  - Uses `ResourceResolver` to resolve the Content Fragment.
  - Exposes clean getters for HTL.

- **AI Description Generation**
  - OSGi service `AiService` + implementation that calls an external AI API.
  - Servlet at `/bin/retailhub/generate-ai` updates `aiDescription` in the Content Fragment.
  - Robust null checks, logging, and fallback description when API fails.

- **Authoring Experience**
  - Product Card dialog provides a Content Fragment path selector.
  - Button inside the dialog triggers AI generation via the servlet.
  - Client-side JS handles the button click and updates the CF field.

- **GraphQL Headless Delivery**
  - GraphQL endpoint configured for `/conf/retailhub`.
  - Queryable in GraphiQL on author.
  - Persisted queries enabled for production-style delivery.
  - Example persisted query URL:
    - `/graphql/execute.json/retailhub/product-list`

- **Quick Headless Test (Author)**
  - A minimal GraphQL fetch can be used to render CF data on a page for validation.
  - Confirms end-to-end CF -> GraphQL -> JSON -> UI rendering.

## Content Fragment Model Fields

- `title` (String)
- `price` (Number)
- `aiDescription` (Rich Text)
- `productImage` (Asset reference)
- `approvalStatus` (String, optional)

## GraphQL Usage

Use GraphiQL on author:
```
http://localhost:4504/aem/graphiql.html
```

Sample query:
```graphql
{
  productList {
    items {
      title
      price
      aiDescription {
        plaintext
      }
    }
  }
}
```

Persisted query (example):
```
http://localhost:4504/graphql/execute.json/retailhub/product-list
```

## Local Build

```
mvn -B clean install -PautoInstallPackage
```

## Notes

- This setup is validated on Author for learning and local testing.
- For production headless delivery, publish instance and dispatcher/CDN should be used with proper permissions.

## What Was Achieved

- CF-based product data rendering in HTL via Sling Model.
- AI description generation stored back into the CF.
- GraphQL endpoint and persisted queries for headless delivery.
- End-to-end verification of data through GraphQL and UI.

