🛍 Retail Hub AEM
Intelligent Product Experience Platform (Enterprise Headless Architecture)
<p align="center"> <img src="https://img.shields.io/badge/AEM-6.5-blue" /> <img src="https://img.shields.io/badge/Architecture-Headless--Ready-black" /> <img src="https://img.shields.io/badge/GraphQL-Persisted%20Queries-orange" /> <img src="https://img.shields.io/badge/AI-Integrated-success" /> </p>
🚀 Executive Overview

Retail Hub AEM is an enterprise-grade, AI-augmented product experience platform built on Adobe Experience Manager 6.5.

It demonstrates how modern retail systems can combine:

Structured Content Fragment modeling

Clean Sling Model architecture

AI-powered content enrichment

GraphQL-based headless delivery

Persisted query optimization

This project reflects real-world scalable AEM architecture, not just component-level implementation.

🏗 Architecture Philosophy

Retail Hub bridges traditional AEM authoring workflows with API-first commerce delivery.

It enables:

Author-managed product data

Automated AI marketing copy generation

Server-side rendered product components

Headless JSON APIs for external consumers

Production-ready persisted GraphQL queries

Designed for storefronts, PWAs, mobile apps, and omnichannel ecosystems.

✨ Core Capabilities
🔹 Product Card Component

Resource Type: retailhub/components/productcard

HTL view with Sling Model backend

Reads structured Content Fragment data

Renders title, price, AI description, image

Clean separation of model and presentation

Demonstrates scalable component engineering practices.

🔹 Sling Model Architecture

The Sling Model ensures structured and safe data access:

Adapts from Resource

Resolves productFragmentPath

Fetches Content Fragment via ResourceResolver

Exposes validated getters to HTL

This promotes maintainability, reusability, and enterprise-grade code hygiene.

🔹 AI-Powered Description Engine

Integrated AI pipeline for automated product marketing content.

OSGi service: AiService

Backend servlet: /bin/retailhub/generate-ai

Updates aiDescription field programmatically

Includes logging, fallback logic, and null-safety

Accelerates content onboarding while reducing manual effort.

🔹 Enhanced Authoring Experience

Dialog-based CF selector

One-click “Generate with AI” action

Lightweight JS triggers backend servlet

Instant Content Fragment updates

Authors stay inside AEM — no external tooling required.

🔹 GraphQL Headless Layer

Configured under:
/conf/retailhub

Supports:

GraphiQL testing

Runtime GraphQL execution

Persisted queries for production APIs

Example:

/graphql/execute.json/retailhub/product-list


Optimized for headless storefronts and API-driven commerce platforms.

📄 Content Fragment Model
Field	Type	Purpose
title	String	Product name
price	Number	Pricing data
aiDescription	Rich Text	AI-enhanced marketing content
productImage	Asset Reference	Visual representation
approvalStatus	String (Optional)	Workflow governance

Structured modeling ensures scalable content governance.

🔎 Example GraphQL Query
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


Persisted Query Endpoint:

http://localhost:4504/graphql/execute.json/retailhub/product-list

🛠 Local Deployment
mvn -B clean install -PautoInstallPackage


Validated on AEM 6.5 Author instance.

🎯 Enterprise Value Delivered

Retail Hub AEM demonstrates:

Structured content governance

Clean component-model separation

AI-assisted author workflows

Headless-first API architecture

Production-style GraphQL implementation

Scalable commerce content foundation

This project showcases the ability to design and implement modern, intelligent digital commerce solutions within AEM.