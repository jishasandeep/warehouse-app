# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
My Recommendation: Standardize on Repository + Domain Model approach

Why:
- Consistency across the codebase
- Better testability (repositories are mockable)
- Cleaner separation between domain and infrastructure
- Entity classes aren't polluted with persistence logic
- Scales better as business logic grows
- Follows domain-driven design principles
Refactoring Strategy:
For Store - Active Record → Repository
For Product - Keep style, enhance consistency
For Warehouse - Complete unfinished work


```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Approach 1: OpenAPI Code Generation (API-First)
Pros
Single contract source (YAML)
Strong contract enforcement (compiler + spec)
Auto documentation & client SDKs
Consistent APIs across services
Breaking changes visible early
Cons
Less coding freedom (must follow spec)
Extra build/gen step
Mapping needed (API models ≠ domain models)
Slower change cycle (edit spec → regenerate)

Approach 2: Hand-Coded APIs (Code-First)
Pros
Fast development & refactoring
Full flexibility in design
Direct use of domain models
No generation complexity
Cons
Spec and code can drift
Documentation effort is manual
No easy client SDK generation
Risk of unnoticed breaking changes
Consistency depends on developers


My Recommendation: Go API-First (Code Generation)
Why:
Prevents API/documentation drift
Catches breaking changes early
Enables client generation
Better for team collaboration and scaling
Industry standard for enterprise APIs
Implementation Path:
Keep Warehouse approach as template
Migrate Product & Store to OpenAPI specs
Generate interfaces + data beans from YAML
Map generated beans to domain models in implementation
Result: Best of both worlds—contract safety + development flexibility
```
----
3. Given that you have limited time and resources for implementing tests for this project, what would be your approach/plan implementing those? Why?

**Answer:**
```txt
With limited resources, 100% coverage is not the goal—risk mitigation is. So I would focus on critical paths where bugs cause the most damage.
My Prioritization
Phase 1 - Critical Infrastructure (Highest ROI)
Phase 2 - Repository Layer
Phase 3 - Integration Tests
Why This Order
The testing pyramid is upside-down for most teams. They write unit tests for things that don't fail (like getters/setters), then skip integration tests where real bugs happen. I would flip that:

50% E2E tests - Catch real production issues
30% integration - Repository + resource layer contracts
20% unit tests - Domain logic and critical calculations

What I would Skip
I would skip testing Jackson serialization, Panache internals, REST annotations—that's framework responsibility. I would focus the limited time on business logic and data integrity.

```