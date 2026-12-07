---
marp: true
theme: gaia
#theme: uncover
class: invert
author: "Ludger Solbach"
---
# Overarch
## Shared Architecture Knowledge for Humans and AI
### Ludger Solbach
![bg cover 100%](./images/overarch.jpg)

---
<!-- paginate: true -->
<!-- header: "overarch - data driven modelling" -->
<!-- footer: "Ludger Solbach" -->

# The problem

Understanding complex systems

---
# Traditional Problems

* Systems get complex
  * Difficult to reason about

* Architecture is implicit
  * No or outdated architecture documentation
    * Knowledge in the heads of a few people
    * Knowledge lost when people leave the project
    * Onboarding new collegues is problematic

---
# Agentic Coding Problems

* Context size and token costs
  * Documents and code fill up the the context

* Amount of code written overwhelms humans
  * Human detachment from the codebase
  * Missing understanding of the system

---
# Overarch

* Shared knowledge graph for humans and agents
  * Source of truth for the architecture
  * Different levels and views
    * enterprise, business, system, software, infrastructure
  * Discoverable for humans and agents

---
# The Model

* Plain text files in git repositories
  * versioning and conflict resolution via git
  * EDN format (convertible to JSON)
    * No lock-in

* Composeable and reuseable
  * namespaced element ids

* Queryable via selection criteria

---
# The CLI

* reads all model files in a given path
* executes queries and provides results
* generates artifacts
  * documentation
  * reports
  * code generation
  * ...

---
# Artifact generation

* generates diagrams and textual documentation
  * consistent architecture documentation
    * e.g. using the arc42 template
  * artifacts for model elements and views
  * template based generation
    * customizable per project

---
# The Agent Skills

* Basic Skills
  * modelling
    * create and edit overarch models in a consistent way
  * querying
    * Answer questions based on the model (knowledge graph)
    * Retrieve architecture knowledge without context pollution


---
# The Agent Skills

* Agentic Workflow

---
# Benefits

* Transparency for complex systems
* Answered questions
* Agent specific
  * Reduced context pollution and token costs
  