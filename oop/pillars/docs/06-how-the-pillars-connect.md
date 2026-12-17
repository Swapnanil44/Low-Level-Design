# 6. How the Pillars Work Together

[← 5. Putting it together](05-putting-it-together.md) · [Overview](../README.md) · **Next:** [7. Rapid-fire Q&A →](07-interview-qa.md)

---

One line of `RideApp`, `r3.complete(card)`, uses all four:
| Pillar | What it does in `r3.complete(card)` | Without it |
|---|---|---|
| **Encapsulation** | `Ride` checks the status is `STARTED`, and sets `fare` and `COMPLETED` together, only after payment succeeds | Any code could mark an unpaid ride as completed |
| **Abstraction** | `Ride` calls `payment.pay(..)` and never sees tokens or gateways | `Ride` would contain the bank-call code |
| **Inheritance** | `LuxuryCar` gets `fare()` from `Vehicle` and `baseFare()` from `Car` | Every vehicle class copies the fare formula |
| **Polymorphism** | `vehicle.fare(..)` runs `LuxuryCar`'s rate; `payment.pay(..)` runs `CardPayment`'s code | An `instanceof` chain in `Ride` that breaks with every new type |

**Interview one-liner:**
> *"**Encapsulation** keeps an object's data valid by hiding it behind methods that enforce the rules. **Abstraction** hides how something works behind a simple interface. **Inheritance** lets related classes share code through an IS-A relationship. **Polymorphism** lets one call behave differently depending on the actual object. In a ride app: the wallet guards its balance, `PaymentMethod` hides the bank calls, `Car` and `Bike` extend `Vehicle`, and `vehicle.fare()` gives each vehicle's own price."*

---

**Next:** [7. Rapid-fire Q&A →](07-interview-qa.md)
