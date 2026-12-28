# Lộ trình học Design Pattern với Java

Tài liệu gồm phần nền tảng, 23 pattern của GoF (Gang of Four) xếp theo thứ tự nên học, và phần tổng hợp. Ví dụ chạy được trên Java 17.

## Tìm nhanh

| Bạn cần | Mở |
|---|---|
| Biết vấn đề, chưa biết dùng pattern nào | [Chọn pattern theo vấn đề](docs/24-tong-hop.md#1-chọn-pattern-theo-vấn-đề) |
| Phân biệt hai pattern giống nhau | [Các cặp dễ nhầm](docs/24-tong-hop.md#2-các-cặp-dễ-nhầm) |
| Ôn OOP, SOLID, UML | [Nền tảng](docs/00-nen-tang.md) |
| Tự kiểm tra kiến thức | [Câu hỏi ôn tập](docs/on-tap.md) |

Tìm theo tên, mỗi pattern một file:

| Nhóm | Pattern |
|---|---|
| **Khởi tạo object** | [Factory Method](docs/03-factory-method.md) · [Abstract Factory](docs/16-abstract-factory.md) · [Builder](docs/04-builder.md) · [Prototype](docs/20-prototype.md) · [Singleton](docs/07-singleton.md) |
| **Ghép object và class** | [Adapter](docs/06-adapter.md) · [Bridge](docs/17-bridge.md) · [Composite](docs/13-composite.md) · [Decorator](docs/05-decorator.md) · [Facade](docs/11-facade.md) · [Flyweight](docs/21-flyweight.md) · [Proxy](docs/12-proxy.md) |
| **Hành vi, giao tiếp** | [Chain of Responsibility](docs/14-chain-of-responsibility.md) · [Command](docs/10-command.md) · [Interpreter](docs/23-interpreter.md) · [Iterator](docs/15-iterator.md) · [Mediator](docs/18-mediator.md) · [Memento](docs/19-memento.md) · [Observer](docs/02-observer.md) · [State](docs/09-state.md) · [Strategy](docs/01-strategy.md) · [Template Method](docs/08-template-method.md) · [Visitor](docs/22-visitor.md) |

Trong VS Code, bấm `Cmd+P` rồi gõ tên pattern, ví dụ `observer`, để mở thẳng file.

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

### Giai đoạn 1: Pattern dùng hằng ngày ([câu hỏi ôn tập](docs/on-tap.md#giai-đoạn-1))

Với mỗi pattern, hãy để ý xem nó tách phần hay thay đổi nào ra khỏi phần ổn định.

- [ ] [1. Strategy](docs/01-strategy.md): thay đổi thuật toán ([thực hành](p01_strategy/README.md))
- [ ] [2. Observer](docs/02-observer.md): báo cho nhiều nơi khi có sự kiện ([thực hành](p02_observer/README.md))
- [ ] [3. Factory Method](docs/03-factory-method.md): để class con quyết định tạo gì ([thực hành](p03_factory_method/README.md))
- [ ] [4. Builder](docs/04-builder.md): tạo object nhiều tham số ([thực hành](p04_builder/README.md))
- [ ] [5. Decorator](docs/05-decorator.md): bọc thêm tính năng ([thực hành](p05_decorator/README.md))
- [ ] [6. Adapter](docs/06-adapter.md): nối hai interface không khớp ([thực hành](p06_adapter/README.md))
- [ ] [7. Singleton](docs/07-singleton.md): chỉ một instance ([thực hành](p07_singleton/README.md))

**Đạt khi:** tự viết lại được từng pattern mà không nhìn tài liệu, và nêu được một trường hợp không nên dùng nó.

### Giai đoạn 2: Pattern thường gặp ([câu hỏi ôn tập](docs/on-tap.md#giai-đoạn-2))

- [ ] [8. Template Method](docs/08-template-method.md): cố định các bước, thay chi tiết ([thực hành](p08_template_method/README.md))
- [ ] [9. State](docs/09-state.md): hành vi đổi theo trạng thái ([thực hành](p09_state/README.md))
- [ ] [10. Command](docs/10-command.md): biến hành động thành object ([thực hành](p10_command/README.md))
- [ ] [11. Facade](docs/11-facade.md): một cửa vào đơn giản ([thực hành](p11_facade/README.md))
- [ ] [12. Proxy](docs/12-proxy.md): kiểm soát truy cập ([thực hành](p12_proxy/README.md))
- [ ] [13. Composite](docs/13-composite.md): cấu trúc cây ([thực hành](p13_composite/README.md))
- [ ] [14. Chain of Responsibility](docs/14-chain-of-responsibility.md): chuỗi xử lý ([thực hành](p14_chain_of_responsibility/README.md))
- [ ] [15. Iterator](docs/15-iterator.md): duyệt tuần tự ([thực hành](p15_iterator/README.md))
- [ ] [16. Abstract Factory](docs/16-abstract-factory.md): tạo cả họ object ([thực hành](p16_abstract_factory/README.md))

**Đạt khi:** phân biệt được Strategy với State, và Decorator với Proxy với Adapter.

### Giai đoạn 3: Pattern ít gặp hơn ([câu hỏi ôn tập](docs/on-tap.md#giai-đoạn-3))

- [ ] [17. Bridge](docs/17-bridge.md): tách hai chiều thay đổi ([thực hành](p17_bridge/README.md))
- [ ] [18. Mediator](docs/18-mediator.md): giao tiếp qua trung gian ([thực hành](p18_mediator/README.md))
- [ ] [19. Memento](docs/19-memento.md): lưu và khôi phục trạng thái ([thực hành](p19_memento/README.md))
- [ ] [20. Prototype](docs/20-prototype.md): tạo object bằng cách sao chép ([thực hành](p20_prototype/README.md))
- [ ] [21. Flyweight](docs/21-flyweight.md): dùng chung dữ liệu để tiết kiệm bộ nhớ ([thực hành](p21_flyweight/README.md))
- [ ] [22. Visitor](docs/22-visitor.md): thêm thao tác mới cho một họ class ([thực hành](p22_visitor/README.md))
- [ ] [23. Interpreter](docs/23-interpreter.md): diễn giải ngôn ngữ nhỏ ([thực hành](p23_interpreter/README.md))

**Đạt khi:** hiểu ý tưởng và nhận ra được pattern trong code người khác. Không cần thuộc lòng.

### Giai đoạn 4: Tổng hợp ([tài liệu](docs/24-tong-hop.md))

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
