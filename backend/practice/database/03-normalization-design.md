# 03 - Normalization & Database Design — Practice

Source: [03 - Normalization & Database Design](../../database/notes/03-normalization-design.md)

## Practice Exercises

1. **Basic — Reach 1NF.** Given `customer(id, name, phones)` with `phones='111, 222'`, split it into two `(id, name, phone)` rows or a `customer_phone` table. Expected: no multi-valued cell; `(1,'Arjun','111')`, `(1,'Arjun','222')`.
2. **Intermediate — Remove partial dependency (2NF).** In `order_line(order_id, product_id, product_name)` where `product_name` depends only on `product_id`, move it to `product(id, name)`. Expected: `order_line(order_id, product_id, qty)` + `product`.
3. **Challenge — Remove transitive dependency (3NF).** Decompose `employee(id, name, dept_id, dept_name)` into `employee(id, name, dept_id)` and `department(dept_id, dept_name)`. Expected: no non-key attribute depends on another non-key attribute.
