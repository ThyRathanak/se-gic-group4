# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-


## Task 3: the strict-stubs failure

The test initially failed with the following UnnecessaryStubbingException:

```text
org.mockito.exceptions.misusing.UnnecessaryStubbingException:

Unnecessary stubbings detected.
Clean & maintainable test code requires zero unnecessary code.
Following stubbings are unnecessary (click to navigate to relevant line of code):
1. -> at edu.itc.shop.service.ProductServiceTest.strictStubsDemo(ProductServiceTest.java:135)
Please remove unnecessary stubbings or use 'lenient' strictness.
More info: javadoc for UnnecessaryStubbingException class.
```

**Fix:** Removed the unused Mockito stub from strictStubsDemo(). The test now contains only a meaningful assertion, eliminating the unnecessary stubbing.


## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | |
| ProductControllerTest | web slice | |
| ProductRepositoryTest | JPA slice | |
| JwtFilterTest | web slice with security | |

## Task 5: coverage

Line coverage of the whole project: 82.94% (243 of 293 lines). The 80% gate excludes ShopApplication and DTO classes.

The three classes with the lowest coverage:

1. edu.itc.shop.ShopApplication — 25.0% (excluded from the gate)
2. edu.itc.shop.web.ProductPageController — 33.3%
3. edu.itc.shop.service.ProductService — 68.2%

## Other observations

-
