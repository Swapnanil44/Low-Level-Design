# 7. Rapid-Fire Interview Q&A

[← 6. Putting it together](06-putting-it-together.md) · [Overview](../README.md)

---

**General**
- *What are the relations between classes?* Between objects: dependency, association, aggregation, composition (weakest to strongest). Between types: generalization (`extends`) and realization (`implements`).
- *How are aggregation and composition related to association?* Both are special kinds of association that also mean "whole and part".
- *How do you tell them apart in code?* No field → dependency. A field → association. A field holding parts that come from outside and can be shared → aggregation. A field holding parts the whole creates and never shares → composition.
- *Why choose the weakest relation that works?* Every stronger link is one more thing to keep correct and one more reason for a change in one class to break another.

**Association**
- *Definition?* A lasting link: one object keeps a reference to another in a field. Neither owns the other.
- *Navigability?* Which side can reach the other. An arrowhead means one way; no arrowheads means both ways.
- *Multiplicity?* How many objects at each end: `1`, `0..1`, `*`, `1..*`. In Java: a required field, a field that may be `null`, a collection.
- *Risk of a two-way association?* The two ends can disagree. Change both in one method, and hide the other side's setter.
- *Another two-way trap?* `toString`, `equals` or `hashCode` that follow the link both ways recurse forever (`StackOverflowError`).
- *Association class?* A class that *is* a link and carries data of its own. `Order` links a customer and a restaurant and has a status and items.

**Aggregation**
- *Definition?* A whole and part where the part lives on its own: created outside, possibly shared, and it outlives the whole.
- *UML?* A solid line with a hollow diamond at the whole.
- *Examples?* Playlist–Song, Team–Player, Department–Professor, `CuratedList`–`Restaurant`.
- *In Java?* A field filled through the constructor or an `add` method with objects someone else created. It looks the same as association; the difference is meaning.

**Composition**
- *Definition?* A whole and part where the whole creates and owns the part. The part is never shared, and its life is controlled by the whole.
- *UML?* A solid line with a filled diamond at the whole. The multiplicity at the whole's end is `1` or `0..1`.
- *Examples?* House–Room, Book–Chapter, `Order`–`OrderLine`.
- *How do you enforce it in Java?* Create the parts inside the whole, never store a part or list passed in, return read-only views or copies, make the parts immutable, and hide the part's constructor (package-private, or a nested class with a `private` constructor).
- *Java has no `delete`: how can the part "die with the whole"?* When nothing refers to the whole, the garbage collector reclaims it and its parts, because nothing else owned them.
- *Aggregation or composition, one test?* "If the whole is deleted, should the parts go too?" Yes → composition.
- *Is "prefer composition over inheritance" about the filled diamond?* It means HAS-A in general (hold an object instead of extending its class). The filled diamond is the strictest kind of HAS-A.

**Dependency**
- *Definition?* A uses B briefly: a parameter, local variable, return type, static call or exception type. No field.
- *UML?* A dashed line with an open arrowhead, from the user to the used.
- *What does the arrow tell you?* If the class at the head changes, the class at the tail may break.
- *Dependency vs association?* Not stored vs stored in a field. The same two classes can be linked either way; it's a design choice.
- *Hidden dependency?* A `new` or a static call (`LocalTime.now()`) buried in a method body. The signature doesn't show it and tests can't replace it. Pass it in instead: dependency injection.

**Realization**
- *Definition?* A class implements the contract of an interface.
- *UML?* A dashed line with a hollow triangle at the interface, which is marked `<<interface>>`.
- *Realization vs generalization?* `implements` (dashed line) vs `extends` (solid line). Extending an abstract class, and an interface extending an interface, are both generalization.
- *How many interfaces can one class realize?* Any number. A class can extend only one class.
- *What must a realizing class do?* Implement every abstract method as `public`, or be declared `abstract` itself.
- *Where's the Dependency Inversion Principle?* `Order` depends on the `Coupon` interface, and `FlatCoupon` realizes it. Both depend on the abstraction, not on each other.

**UML symbols**
- *Visibility?* `+` public, `-` private, `#` protected, `~` package-private.
- *Static and abstract?* Static is underlined; abstract is in *italics* (or marked `{abstract}`).
- *Six lines, in one breath?* Dashed arrow = dependency. Solid arrow = association. Hollow diamond = aggregation. Filled diamond = composition. Solid hollow triangle = generalization. Dashed hollow triangle = realization.
- *Where does the diamond go?* On the **whole**. The triangle goes on the **parent** type. The arrowhead goes on the class being **used** or **known**.
- *Do you list a reference field in the box?* No. A reference to another class of the design is drawn as a line, labelled with the field name. Simple types (`String`, `int`, enums) stay in the box.

---

### Where this leads next
- **SOLID principles**: you've seen Dependency Inversion (`Order` and `Coupon`), Open/Closed (a new coupon type is one new class) and Single Responsibility (printing moved out of `Order` into `BillPrinter`).
- **Design patterns**: each pattern is a particular arrangement of these six lines. The Strategy pattern, for example, is the `Order` and `Coupon` shape: a class uses an interface that several classes realize, and the behaviour changes with whichever one is passed in.

[← Back to the overview](../README.md)
