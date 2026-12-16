# Assessment: `node.md.cmb`

**Date:** December 16, 2026 (second pass, after the template changes of the same day)  
**Subject:** [templates/docs/node.md.cmb](../../templates/docs/node.md.cmb)  
**Supersedes:** the earlier assessments of October 29 and December 16, 2026

## Verdict

The template is **still selective, not complete**. This pass fixed three of the earlier defects (the `:implementation` direction, the method parameters and the process-view heading). It also added several sections (`:permission-of`, `:collaborates-with`, transitions, `:level`, ID). Two of the new sections are broken: **Transitions** and **Collaborations** both pass the wrong kind of data to the table helpers. Roughly half of the relation types and most node families still have no output.

The generation config applies the template to every `:model-node?` except `:field`, `:method` and `:function` (see [gencfg.edn](../../templates/gencfg.edn)). Fields and methods are emitted inside the page of their parent. The node and relation inventory is defined in [element.clj](../../src/org/soulspace/overarch/domain/element.clj).

This assessment is a static review. The template was not rendered.

## Changes since the previous pass

| Change | Assessment |
|---|---|
| `:implementation` now uses `referred-nodes` for "Implements" | Correct for a class (it lists its interfaces). The reverse direction is now missing, see below. |
| Method parameters use `(m/children model method)` | Fixed. |
| Process view is headed "Process View" | Fixed. |
| Properties table gained an **ID** row | Done. |
| `:level` is rendered under a "Level" heading | Done, but outside the Properties table. |
| "Permission of" and "Permissions" sections for `:permission-of` | Correct directions. `:element` was added to `type->name` in [text.clj](../../templates/lib/text.clj), so the heading reads "Element". |
| Leading blank lines for Forks and Joins | Done. |
| Local `type->name` removed from the template | Fine. It was unused. |
| Two element reports added to [gencfg.edn](../../templates/gencfg.edn) | Unrelated to this template. |

## Defects

| # | Defect | Effect |
|---|---|---|
| 1 | **Transitions** (line 444) filters `children` for `:join` nodes, a copy-paste error. It then passes those nodes to `md/relation-description-table`, which expects relations. | Wrong data. With joins it renders rows built from nodes with no `:from`/`:to`. With no joins it renders nothing. State transitions are never shown. |
| 2 | **Collaborations** (line 310) passes `referred-relations` to `md/node-description-table`, which expects nodes. | Rows link to relations instead of organization units. Relations usually have no `:name`, so the links are empty. Only the outgoing direction is covered, and the partner may be an organization, not only an org-unit. |
| 3 | The instance sections still pass `:version` and `:type`, and the artifact section passes `:subject` (lines 578, 670, 676). The helper uses the argument only as the column heading. | The headings read "Version" and "Type". "Instances" should list container instances. |
| 4 | There is no "Implemented by" section for `:implementation`. | An interface page no longer lists its implementers. Before the fix it listed them under the wrong heading. |
| 5 | Minor: `properties-table` was removed, but the bindings `instance-of`, `instances`, `version-of`, `versions`, `requires` and `parent` are still unused. Several `##` headings still lack a leading blank line (Concepts, Systems, Containers, Packages and others). The Properties table cells lack a space before `\|` for some rows. | Dead code and cosmetic problems. |

## Missing properties

| Property | Status |
|---|---|
| `:collapsed` | Not rendered. It is view-related, so low priority. |
| Use case `:ext-points` | Documented in [modelling.md](../../doc/topics/modelling.md). Not rendered. (`:level` is now rendered.) |
| Code attributes `:type`, `:scope`, `:visibility`, `:abstract`, `:optional`, `:value`, `:stereotype` | Used by the PlantUML code renderer ([uml.clj](../../templates/lib/plantuml/uml.clj)). Fields and methods show only `:type` and `:desc`. Other code nodes show none. |
| Relation attributes | The relation tables show from, name, to, `:tech` (technical tables only) and `:desc`. The relation type, `:maturity`, `:tags`, `:doc` and `:index` are missing. |
| `:doc/links` | Rendered, but it appears in neither the spec nor the documentation. |

## Missing relations

There is no generic fallback. The bindings `referring-nodes`, `referred-nodes`, `referring-relations` and `referred-relations` at the top of the template are never rendered. "Other Relations" covers `:rel` only.

### Not rendered at all

| Relation | Typical referring → referred |
|---|---|
| `:response` | callee → caller (system, container, component, person) |
| `:step` | step between architecture nodes in a dynamic view |
| `:generalizes` | actor → actor, use case → use case |
| `:part-of` | concept → concept |
| `:triggers` | domain event or policy → command or event |
| `:transition` | state ↔ state (including start, end, fork, join, choice and history states). The new section is broken (defect 1). |
| `:granted-for` | permission → role |
| `:aggregation`, `:association`, `:composition`, `:dependency` | class, interface, enum or schema → class, interface, enum or schema |
| `:constraint-for`, `:control-for`, `:decision-for` | constraint, control or decision → target node |
| `:goal-for`, `:non-goal-for` | goal or non-goal → target node |
| `:regulation-for`, `:risk-for`, `:test-for` | regulation, risk or test → target node |
| `:stakeholder-of` | stakeholder → target node |

### Partially rendered

| Relation | Rendered | Missing |
|---|---|---|
| `:collaborates-with` | Outgoing relations only, rendered incorrectly (defect 2) | Correct rendering, plus the incoming direction (organization or org-unit ↔ organization or org-unit) |
| `:implements` | Process, use case, requirement, decision and state machine, in both directions | All other node types (for example a component or class implementing a capability) |
| `:role-in` | Targets process, organization and org-unit. Roles are shown as persons only. | Other targets, such as systems |
| `:responsible-for` | Targets context-boundary, system, container and capability. Responsible parties organization and org-unit. | Targets: component, process, regulation, person. Responsible parties: person and other source types. |
| `:required-for` | Capability targets only | What is required for this node (`requires` is bound but not rendered) |
| `:contained-in` | Children of selected types, plus the first parent | Children of the types listed below, and parents beyond the first |
| `:deployed-to` | Containers deployed to nodes | `:container-instance` and `:artifact` as sources |
| `:implementation` | Interfaces implemented by a class | Implementers of an interface (defect 4) |
| `:inheritance` | Both directions, as plain link lists | Descriptions |

### Node types without a containment section

- **Roles and permissions:** person, permission
- **Deployment:** container-instance, artifact
- **Use cases and states:** use-case, actor, state-machine
- **Code:** annotation, enum, enum-value, function, namespace, parameter, protocol, schema, stereotype
- **Process:** capability, process, regulation, constraint, control, decision, goal, information, knowledge, non-goal, requirement, risk, stakeholder, test, version
- **Domain:** domain, bounded-context, aggregate, entity, value, domain-event, policy, command

The code section still carries the TODO for functions and enums. Resolved views exist only for concept, process, use-case, system, container, component, code (package, class, interface), deployment-node and organization elements. State machines and domain elements have none.

## Recommendations

1. Fix defects 1–4:
   - Transitions: use `referring-relations` and `referred-relations` with `:el :transition`, passed to `md/relation-description-table`.
   - Collaborations: use `referring-nodes` and `referred-nodes` with `:el :collaborates-with`.
   - Instance headings: pass `:container-instance` (or add a name for it in `type->name`).
   - Implementers: add an "Implemented by" section from `referring-nodes` with `:el :implementation`.
2. Add a generic relation fallback built from the unused `referring/referred-relations` bindings. It should exclude the types already covered and include a relation-type column.
3. Add a generic children table for the node types without a section.
4. Add the missing properties: `:ext-points` and the code attributes.
5. Add focused render tests for transitions, collaborations, the instance headings and both `:implementation` directions.
6. Decide whether the template is meant to be complete. If not, describe it as selective documentation.
