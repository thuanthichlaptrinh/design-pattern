# Lộ trình học Design Pattern với Java

Tài liệu gồm phần nền tảng, 23 pattern của GoF (Gang of Four) xếp theo thứ tự nên học, và phần tổng hợp. Ví dụ chạy được trên Java 17.

## Cần biết trước

- Cú pháp Java cơ bản: class, constructor, collection, exception.
- Lambda và functional interface ở mức đọc hiểu được.
- `record`: cách viết ngắn gọn một class chỉ chứa dữ liệu không đổi.
- Stream cơ bản: `map`, `filter`, `sum`, `forEach`.
- Đa luồng cơ bản: `Thread`, `synchronized`. Chỉ cần khi học tới Singleton.

Chưa cần biết Spring. Các ghi chú về Spring chỉ để bạn nhận ra pattern khi gặp.

## Lộ trình

Nhịp gợi ý: mỗi buổi một mục. Với 3 buổi mỗi tuần, toàn bộ 30 mục hết khoảng 10 tuần. Giai đoạn 0 và 1 quan trọng nhất, đừng học vội.

### Giai đoạn 0: Nền tảng ([tài liệu](docs/00-nen-tang.md))

- [ ] Design pattern là gì, cách đọc sơ đồ
- [ ] OOP, composition và inheritance
- [ ] SOLID

**Đạt khi:** nhìn một class, bạn chỉ ra được nó vi phạm nguyên tắc nào và vì sao điều đó gây khó khi thay đổi.

### Giai đoạn 1: Pattern dùng hằng ngày ([tài liệu](docs/01-pattern-co-ban.md))

- [ ] [1. Strategy](docs/01-pattern-co-ban.md#1-strategy): thay đổi thuật toán ([bài thực hành](p01_strategy/README.md))
- [ ] [2. Observer](docs/01-pattern-co-ban.md#2-observer): báo cho nhiều nơi khi có sự kiện
- [ ] [3. Factory Method](docs/01-pattern-co-ban.md#3-factory-method): để class con quyết định tạo gì
- [ ] [4. Builder](docs/01-pattern-co-ban.md#4-builder): tạo object nhiều tham số
- [ ] [5. Decorator](docs/01-pattern-co-ban.md#5-decorator): bọc thêm tính năng
- [ ] [6. Adapter](docs/01-pattern-co-ban.md#6-adapter): nối hai interface không khớp
- [ ] [7. Singleton](docs/01-pattern-co-ban.md#7-singleton): chỉ một instance

**Đạt khi:** tự viết lại được từng pattern mà không nhìn tài liệu, và nêu được một trường hợp không nên dùng nó.

### Giai đoạn 2: Pattern thường gặp ([tài liệu](docs/02-pattern-trung-cap.md))

- [ ] [8. Template Method](docs/02-pattern-trung-cap.md#8-template-method): cố định các bước, thay chi tiết
- [ ] [9. State](docs/02-pattern-trung-cap.md#9-state): hành vi đổi theo trạng thái
- [ ] [10. Command](docs/02-pattern-trung-cap.md#10-command): biến hành động thành object
- [ ] [11. Facade](docs/02-pattern-trung-cap.md#11-facade): một cửa vào đơn giản
- [ ] [12. Proxy](docs/02-pattern-trung-cap.md#12-proxy): kiểm soát truy cập
- [ ] [13. Composite](docs/02-pattern-trung-cap.md#13-composite): cấu trúc cây
- [ ] [14. Chain of Responsibility](docs/02-pattern-trung-cap.md#14-chain-of-responsibility): chuỗi xử lý
- [ ] [15. Iterator](docs/02-pattern-trung-cap.md#15-iterator): duyệt tuần tự
- [ ] [16. Abstract Factory](docs/02-pattern-trung-cap.md#16-abstract-factory): tạo cả họ object

**Đạt khi:** phân biệt được Strategy với State, và Decorator với Proxy với Adapter.

### Giai đoạn 3: Pattern ít gặp hơn ([tài liệu](docs/03-pattern-nang-cao.md))

- [ ] [17. Bridge](docs/03-pattern-nang-cao.md#17-bridge): tách hai chiều thay đổi
- [ ] [18. Mediator](docs/03-pattern-nang-cao.md#18-mediator): giao tiếp qua trung gian
- [ ] [19. Memento](docs/03-pattern-nang-cao.md#19-memento): lưu và khôi phục trạng thái
- [ ] [20. Prototype](docs/03-pattern-nang-cao.md#20-prototype): tạo object bằng cách sao chép
- [ ] [21. Flyweight](docs/03-pattern-nang-cao.md#21-flyweight): dùng chung dữ liệu để tiết kiệm bộ nhớ
- [ ] [22. Visitor](docs/03-pattern-nang-cao.md#22-visitor): thêm thao tác mới cho một họ class
- [ ] [23. Interpreter](docs/03-pattern-nang-cao.md#23-interpreter): diễn giải ngôn ngữ nhỏ

**Đạt khi:** hiểu ý tưởng và nhận ra được pattern trong code người khác. Không cần thuộc lòng.

### Giai đoạn 4: Tổng hợp ([tài liệu](docs/04-tong-hop.md))

- [ ] Chọn pattern theo vấn đề và phân biệt các cặp dễ nhầm
- [ ] Lạm dụng pattern và ảnh hưởng của Java hiện đại
- [ ] Bài tập cuối khóa: hệ thống đặt hàng
- [ ] Câu hỏi phỏng vấn

## Cách học một pattern

1. Đọc phần **Vấn đề**, thử tự nghĩ cách giải quyết trước khi đọc tiếp.
2. Đọc **Ý tưởng** và **Các vai**.
3. Tự gõ lại ví dụ, chạy thử, so với kết quả trong tài liệu.
4. Làm **Bài tập**. Viết bản chưa dùng pattern trước, rồi mới refactor.
5. Tự nói lại bằng một câu: pattern này giúp thay đổi cái gì mà không phải sửa cái gì?

## Chạy ví dụ

Mỗi ví dụ có hàm `main` nằm gọn trong một file, tên file ghi ở dòng đầu. Chép vào file đó rồi chạy, không cần Maven:

```bash
java StrategyDemo.java
```

Nếu tiếng Việt bị lỗi font trong terminal, thêm `-Dfile.encoding=UTF-8` ngay sau `java`.

Khi làm bài tập, bạn có thể để code theo từng pattern, chẳng hạn `exercises/01-strategy/`.

## Đọc thêm

- *Head First Design Patterns* (Freeman, Robson): dễ đọc nhất cho người mới, viết bằng Java.
- [Refactoring.Guru](https://refactoring.guru/design-patterns): tra cứu nhanh, có hình minh họa.
- *Effective Java* (Joshua Bloch): đọc các mục về static factory, builder, singleton và composition.
- *Design Patterns* (GoF): sách gốc, nên đọc sau khi đã nắm phần lớn pattern.
