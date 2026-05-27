# Phần 1: Phân tích logic

Sau khi xem xét mã nguồn và đối chiếu với các quy tắc nghiệp vụ của hệ thống quản lý kho, có thể thấy phương thức `updateStock()` đang tồn tại một số lỗi logic dẫn đến việc số lượng tồn kho bị sai lệch. Những lỗi này có thể gây ra tình trạng bán vượt số lượng hàng đang có hoặc dữ liệu giữa hệ thống và cơ sở dữ liệu không đồng bộ.

## Lỗi thứ nhất: Sử dụng loại Exception chưa phù hợp với nghiệp vụ

Trong đoạn mã hiện tại:

```java
if (newStock < 0) {
    throw new IllegalStateException("Resulting stock would be negative");
}
```

Theo yêu cầu nghiệp vụ, hệ thống không cho phép số lượng tồn kho nhỏ hơn 0. Đây là lỗi do dữ liệu đầu vào hoặc thao tác nghiệp vụ không hợp lệ chứ không phải lỗi trạng thái của hệ thống.

Ví dụ:

- Tồn kho hiện tại: 10
- Yêu cầu trừ: -15

Kết quả:

```text
10 + (-15) = -5
```

Hệ thống phát hiện tồn kho âm và ném ra `IllegalStateException`.

Tuy nhiên, trường hợp này phù hợp hơn với `IllegalArgumentException` vì người dùng đã truyền vào dữ liệu làm vi phạm quy tắc nghiệp vụ.

## Lỗi thứ hai: Không lưu dữ liệu sau khi cập nhật

Sau khi thay đổi số lượng tồn kho:

```java
product.setStockQuantity(newStock);
```

Hệ thống không gọi:

```java
productRepository.save(product);
```

Điều này dẫn đến việc dữ liệu chỉ thay đổi trên đối tượng trong bộ nhớ nhưng không được cập nhật vào cơ sở dữ liệu.

Ví dụ:

- Tồn kho ban đầu trong database: 100
- Nhập thêm: 20

Sau khi chạy:

```java
product.setStockQuantity(120);
```

Nếu không gọi `save()`, dữ liệu trong database vẫn là:

```text
100
```

Trong khi hệ thống tạm thời đang hiển thị:

```text
120
```

Điều này gây mất đồng bộ dữ liệu giữa ứng dụng và cơ sở dữ liệu.

## Lỗi thứ ba: Không đảm bảo việc cập nhật được ghi nhận đầy đủ

Một quy tắc nghiệp vụ yêu cầu mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu. Tuy nhiên phương thức hiện tại chỉ thay đổi giá trị của đối tượng rồi trả về kết quả:

```java
return newStock;
```

Nếu không có thao tác lưu dữ liệu thì việc cập nhật gần như không có ý nghĩa vì khi truy xuất lại dữ liệu từ database vẫn nhận giá trị cũ.

## Kết luận

Phương thức `updateStock()` hiện tại có tổng cộng 3 lỗi logic:

- Sử dụng `IllegalStateException` thay vì `IllegalArgumentException` cho lỗi nghiệp vụ.
- Quên gọi `productRepository.save()` sau khi cập nhật tồn kho.
- Không đảm bảo thay đổi tồn kho được ghi nhận vào cơ sở dữ liệu.

Các lỗi trên có thể dẫn đến dữ liệu tồn kho sai lệch, bán vượt số lượng thực tế hoặc dữ liệu hiển thị không khớp với dữ liệu lưu trữ.