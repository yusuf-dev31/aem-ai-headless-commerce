# 🛍 Retail Hub AEM

**Intelligent Product Experience Platform (Enterprise Headless Architecture)**

<p align="center">
  <img src="https://img.shields.io/badge/AEM-6.5-blue" alt="AEM 6.5" />
  <img src="https://img.shields.io/badge/Architecture-Headless--Ready-black" alt="Headless Ready" />
  <img src="https://img.shields.io/badge/GraphQL-Persisted%20Queries-orange" alt="GraphQL" />
  <img src="https://img.shields.io/badge/AI-Integrated-success" alt="AI Integrated" />
</p>

---

## Table of Contents

- [Executive Overview](#executive-overview)
- [Architecture Philosophy](#architecture-philosophy)
- [Core Capabilities](#core-capabilities)
- [Content Fragment Model](#content-fragment-model)
- [GraphQL Implementation](#graphql-implementation)
- [Local Deployment](#local-deployment)
- [Enterprise Value](#enterprise-value)

---

## Executive Overview

Retail Hub AEM is an **enterprise-grade, AI-augmented product experience platform** built on Adobe Experience Manager 6.5. It demonstrates how modern retail systems can combine multiple advanced technologies into a cohesive solution.

### Key Technologies

- **Structured Content Fragment modeling** - Organized, reusable product data
- **Clean Sling Model architecture** - Enterprise-grade backend patterns
- **AI-powered content enrichment** - Automated marketing copy generation
- **GraphQL-based headless delivery** - API-first approach to content
- **Persisted query optimization** - Production-ready query caching

> This project reflects **real-world scalable AEM architecture**, not just component-level implementation.

---

## Architecture Philosophy

Retail Hub bridges traditional AEM authoring workflows with API-first commerce delivery, enabling omnichannel product experiences.

### Core Capabilities

The platform enables:

- ✅ **Author-managed product data** - No developer intervention needed
- ✅ **Automated AI marketing copy generation** - Reduce manual content creation
- ✅ **Server-side rendered product components** - Performance-optimized HTL views
- ✅ **Headless JSON APIs** - External consumer support (storefronts, PWAs, mobile)
- ✅ **Production-ready persisted GraphQL queries** - Optimized API endpoints

**Designed for:** Storefronts, PWAs, mobile apps, and omnichannel ecosystems.

---

## Core Capabilities

### 🔹 Product Card Component

**Resource Type:** `retailhub/components/productcard`

- HTL view with Sling Model backend
- Reads structured Content Fragment data
- Renders title, price, AI description, and image
- Clean separation of model and presentation
- Demonstrates scalable component engineering practices

**Implementation Pattern:**
```
Model: ProductCardModel.java (Sling Model)
├── Adapts from Resource
├── Resolves productFragmentPath
├── Fetches Content Fragment via ResourceResolver
└── Exposes validated getters to HTL

View: productcard.html (HTL)
└── Renders component using model properties
```

---

### 🔹 Sling Model Architecture

The Sling Model ensures **structured and safe data access** following enterprise patterns:

| Responsibility | Implementation |
|---|---|
| **Adaptation** | Adapts from Resource |
| **Resolution** | Resolves `productFragmentPath` |
| **Data Fetching** | Fetches Content Fragment via ResourceResolver |
| **Validation** | Exposes validated getters to HTL |

**Benefits:**
- ✓ Maintainability
- ✓ Reusability
- ✓ Enterprise-grade code hygiene

---

### 🔹 AI-Powered Description Engine

Integrated AI pipeline for **automated product marketing content**.

| Component | Details |
|---|---|
| **OSGi Service** | `AiService` |
| **Backend Servlet** | `/bin/retailhub/generate-ai` |
| **Functionality** | Updates `aiDescription` field programmatically |
| **Features** | Logging, fallback logic, null-safety |

**Workflow:**
1. Author selects product in dialog
2. Clicks "Generate with AI" action
3. Lightweight JS triggers backend servlet
4. Instant Content Fragment updates
5. Authors stay inside AEM — no external tooling required

**Benefits:**
- Accelerated content onboarding
- Reduced manual effort

---

### 🔹 Enhanced Authoring Experience

Seamless integration within AEM's native interface:

- 📋 **Dialog-based CF selector** - Intuitive content selection
- ⚡ **One-click "Generate with AI" action** - Single button operation
- 🔌 **Lightweight JS triggers** - Backend servlet integration
- ⏱️ **Instant updates** - Real-time Content Fragment modifications
- 🎯 **Native AEM experience** - No external tools required

---

### 🔹 GraphQL Headless Layer

Production-ready headless API implementation:

**Configuration Path:** `/conf/retailhub`

**Capabilities:**
- 🧪 GraphiQL testing interface
- 🚀 Runtime GraphQL execution
- 💾 Persisted queries for production APIs

**Example Endpoint:**
```
GET /graphql/execute.json/retailhub/product-list
```

**Optimized for:**
- Headless storefronts
- API-driven commerce platforms
- External consumer integrations

---

## Content Fragment Model

Structured content modeling ensures scalable governance and flexibility:

| Field | Type | Purpose | Required |
|---|---|---|---|
| `title` | String | Product name | ✓ |
| `price` | Number | Pricing data | ✓ |
| `aiDescription` | Rich Text | AI-enhanced marketing content | ✓ |
| `productImage` | Asset Reference | Visual representation | ✓ |
| `approvalStatus` | String | Workflow governance | - |

---

## GraphQL Implementation

### Example GraphQL Query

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

### Persisted Query Endpoint

```
http://localhost:4504/graphql/execute.json/retailhub/product-list
```

**Benefits:**
- ✓ Query validation at build time
- ✓ Reduced payload size
- ✓ Enhanced security
- ✓ Improved performance

---

## Local Deployment

### Prerequisites

- **Maven** 3.6+
- **AEM 6.5** author instance running locally
- **Java** 8+

### Installation

```bash
mvn -B clean install -PautoInstallPackage
```

**Validated on:** AEM 6.5 Author instance

### Verification

1. Navigate to `http://localhost:4502`
2. Check **Tools → Deployment → Packages** for successful installation
3. Verify Content Fragment Model at `/conf/retailhub/settings/dam/cfm/models`
4. Test GraphQL at `/graphql/graphiql.html`

---

## Enterprise Value Delivered

### What This Project Demonstrates

Retail Hub AEM showcases modern digital commerce architecture:

| Capability | Demonstrates |
|---|---|
| **Content Governance** | Structured content fragment modeling |
| **Code Quality** | Clean component-model separation |
| **Author Productivity** | AI-assisted workflow automation |
| **API Architecture** | Headless-first design patterns |
| **Production Readiness** | GraphQL persisted queries |
| **Scalability** | Enterprise commerce foundation |

### Use Cases

- 🏪 **E-commerce Storefronts** - Product catalogs with AI descriptions
- 📱 **Mobile Applications** - Headless API integration
- 🚀 **Progressive Web Apps** - Lightweight API consumption
- 🌐 **Omnichannel Experiences** - Unified product data across channels

---

## Project Structure

```
aem-ai-headless-commerce/
├── core/                    # Java backend (OSGi services, servlets, models)
├── ui.apps/                 # AEM content packages (components, dialogs, configs)
├── ui.content/              # Sample content and workflows
├── ui.tests/                # UI testing suite
├── dispatcher/              # Dispatcher configurations (if applicable)
└── README.md               # This file
```

---

## Support & Resources

For additional help or contributions, please refer to the project issues and documentation within the repository.

---

**Last Updated:** 2026-02-23