# **PHÂN TÍCH NGHIỆP VỤ**

**ĐỀ TÀI: WEBSITE QUẢN LÝ THUÊ – TRẢ PHÒNG KHÁCH SẠN**

## **1\. TỔNG QUAN ĐỀ TÀI**

### **1.1. Giới thiệu**

Website quản lý thuê – trả phòng khách sạn là hệ thống hỗ trợ quản lý thông tin phòng, khách hàng và các hoạt động đặt phòng, thuê – trả phòng một cách khoa học, chính xác và thuận tiện. Hệ thống cung cấp các chức năng tra cứu phòng, đặt phòng trực tuyến, quản lý khách hàng, lập phiếu thuê, ghi nhận trả phòng, thanh toán, quản lý dịch vụ phát sinh và quản lý tài khoản theo quyền hạn.

Website được xây dựng theo mô hình MVC (Model – View – Controller), sử dụng JSP, Servlet để phát triển ứng dụng web và MySQL để lưu trữ dữ liệu.

Website phục vụ ba nhóm nghiệp vụ chính: Customer đặt phòng trực tuyến và sử dụng các dịch vụ của khách sạn; Staff tiếp nhận khách tại quầy, xử lý các đơn đặt phòng trực tuyến và quản lý hoạt động lưu trú; Admin quản lý toàn bộ hệ thống và có đầy đủ quyền của Staff.

### **1.2. Mục tiêu**

* Quản lý tập trung thông tin phòng, loại phòng, khách hàng và tài khoản.  
* Hỗ trợ tìm kiếm phòng, đề xuất phòng phù hợp, kiểm tra khả năng đáp ứng theo thời gian lưu trú và theo dõi tình trạng phòng.  
* Quản lý quy trình đặt phòng trực tuyến, đặt phòng tại quầy, đặt cọc, nhận phòng, trả phòng và thanh toán.  
* Quản lý vệ sinh, bảo trì phòng và các dịch vụ phát sinh trong thời gian lưu trú.  
* Quản lý chương trình khách hàng thân thiết, tích điểm, thăng hạng và áp dụng ưu đãi.  
* Hỗ trợ thông báo trạng thái đơn đặt phòng và các thông tin liên quan đến khách hàng.  
* Hỗ trợ quản lý lịch đặt phòng, đánh giá và phản hồi sau lưu trú.  
* Đáp ứng các chức năng CRUD (Thêm, Xem, Cập nhật, Xóa) và tìm kiếm.  
* Phân quyền theo bốn nhóm Guest, Customer, Staff và Admin.  
* Đảm bảo tính chính xác, nhất quán và bảo mật dữ liệu.

### **1.3. Phạm vi hệ thống**

Hệ thống tập trung vào các nghiệp vụ: quản lý tài khoản và phân quyền, loại phòng, phòng khách sạn, khách hàng, đặt phòng, đặt cọc và hủy phòng, thuê – trả phòng, vệ sinh và bảo trì phòng, dịch vụ phát sinh, hóa đơn và thanh toán, chương trình khách hàng thân thiết, thông báo, lịch đặt phòng, đề xuất phòng, nâng cấp phòng, đánh giá và thống kê cơ bản.

## **2\. ĐỐI TƯỢNG SỬ DỤNG VÀ PHÂN QUYỀN**

Hệ thống gồm bốn nhóm người dùng với quyền hạn khác nhau:

### **2.1. Guest – Khách truy cập**

[Đ1-A1] {Guest là người chưa đăng nhập, được phép xem trang chủ, thông tin giới thiệu khách sạn, danh sách và chi tiết phòng, tìm kiếm phòng theo loại, sức chứa, giá hoặc thời gian lưu trú; đồng thời có thể đăng ký và đăng nhập tài khoản. Guest không được thực hiện các nghiệp vụ đặt phòng, quản lý khách hàng, thuê – trả phòng hoặc truy cập trang quản trị.} Sau khi đăng ký thành công, Guest được cấp tài khoản Customer.

### **2.2. Customer – Khách hàng dùng website**

Customer là khách hàng đã đăng ký và đăng nhập tài khoản, được phép sử dụng các chức năng dành cho khách hàng:

* **Quản lý tài khoản cá nhân:** [Đ1-A4, Đ1-A5] {Xem và cập nhật họ tên, email, số điện thoại, mật khẩu và thông tin cá nhân.}  
* **Tra cứu và đề xuất phòng:** [Đ2-A6] {Xem danh sách, chi tiết phòng và tìm kiếm phòng theo loại, sức chứa, giá, tiện nghi và thời gian lưu trú. Hệ thống có thể đề xuất các loại phòng phù hợp dựa trên nhu cầu và ngân sách.}  
* **Đặt phòng trực tuyến:** [Đ1-E1] {Lựa chọn loại phòng, nhập ngày nhận – trả phòng, số lượng phòng, số lượng khách và gửi yêu cầu đặt phòng; theo dõi trạng thái xác nhận của đơn.}  
* **Quản lý đặt phòng:** [Đ2-A2, Đ2-A3] {Xem lịch sử đặt phòng, chi tiết đơn, thực hiện đặt cọc và hủy đặt phòng theo chính sách của khách sạn.}  
* **Quản lý thanh toán:** [Đ1-B10, Đ2-A2, Đ2-A3] {Xem hóa đơn, thông tin tiền cọc, các khoản thanh toán, hoàn tiền và lịch sử giao dịch.}  
* [Đ2-B1] {**Quản lý dịch vụ phát sinh:** Xem danh sách dịch vụ đã sử dụng trong thời gian lưu trú và chi phí tương ứng.}  
* **Chương trình khách hàng thân thiết:** [Đ3-B1] {Theo dõi điểm tích lũy, hạng thành viên, ưu đãi hiện tại và sử dụng điểm để giảm giá theo quy định.}  
* **Thông báo:** [Đ2-A1] {Nhận thông báo về trạng thái đơn đặt phòng, thời hạn thanh toán tiền cọc, lịch nhận phòng và các thông tin liên quan.}  
* [Đ3-A3] {**Đánh giá dịch vụ:** Gửi đánh giá sau khi hoàn tất lưu trú; xem phản hồi từ khách sạn.}

[Đ1-E5] {Customer chỉ được xem và quản lý thông tin, đơn đặt phòng, hóa đơn, giao dịch và đánh giá thuộc tài khoản của mình; không được truy cập các chức năng quản lý nội bộ.}

### **2.3. Staff – Nhân viên quản lý**

Staff là nhân viên lễ tân hoặc nhân viên quản lý khách sạn, có quyền thực hiện các nghiệp vụ vận hành:

* **Quản lý tài khoản cá nhân:** [Đ1-A4, Đ1-A5] {Xem và cập nhật họ tên, email, số điện thoại, mật khẩu.}  
* **Tra cứu phòng và loại phòng:** [Đ1-D2] {Xem danh sách, chi tiết và tìm kiếm phòng, loại phòng; cập nhật tình trạng phòng như Trống, Đang thuê, Đang dọn dẹp và Bảo trì theo tình hình thực tế.} [Đ1-D1] {Staff không được thêm, sửa hoặc xóa thông tin cơ bản của phòng và loại phòng.} [Đ1-C4] {Trạng thái Đang thuê được hệ thống cập nhật thông qua nghiệp vụ nhận phòng.}  
* **Quản lý khách hàng:** [Đ1-D3] {Xem, tìm kiếm, thêm và cập nhật thông tin khách hàng; tạo hồ sơ khách hàng cho khách đến trực tiếp tại quầy.}  
* **Quản lý đặt phòng:** [Đ1-E6] {Xem và tìm kiếm các đơn đặt phòng trực tuyến; kiểm tra thông tin, tình trạng phòng và xác nhận hoặc từ chối đơn.} [Đ1-E9] {Có thể tạo đơn đặt phòng thay cho khách đến trực tiếp tại quầy.}  
* **Quản lý tiền cọc và hủy phòng:** [Đ2-A2, Đ2-A3, Đ2-A4] {Ghi nhận, kiểm tra tiền cọc; xử lý yêu cầu hủy, hoàn tiền hoặc khấu trừ tiền cọc theo chính sách của khách sạn; xử lý các trường hợp khách không đến nhận phòng.}  
* **Quản lý thuê phòng:** [Đ1-B8] {Thực hiện thủ tục nhận phòng, phân công phòng thực tế, lập phiếu thuê/lưu trú và ghi nhận thông tin khách, phòng, thời gian lưu trú.}  
* **Quản lý trả phòng và thanh toán:** [Đ1-B9, Đ1-B10] {Theo dõi các lượt lưu trú đang hoạt động, xác nhận trả phòng, tính tiền, lập hóa đơn và ghi nhận các khoản thanh toán.}  
* **Quản lý vệ sinh và bảo trì:** [Đ2-B2] {Tiếp nhận công việc dọn dẹp sau khi khách trả phòng, cập nhật trạng thái vệ sinh, ghi nhận sự cố và chuyển phòng sang trạng thái Bảo trì khi cần thiết.}  
* **Quản lý dịch vụ phát sinh:** [Đ2-B1] {Ghi nhận dịch vụ khách sử dụng trong thời gian lưu trú, số lượng và chi phí tương ứng để tổng hợp vào hóa đơn.}  
* **Quản lý nâng cấp phòng:** [Đ2-B3] {Kiểm tra khả năng đáp ứng, thực hiện đổi sang phòng khác theo yêu cầu của khách và ghi nhận phần chênh lệch giá.}  
* [Đ3-A4] {**Quản lý đánh giá:** Xem đánh giá của khách hàng và phản hồi các đánh giá theo quyền được cấp.}  
* **Quản lý khách hàng thân thiết:** [Đ3-B1] {Tra cứu hạng thành viên, điểm tích lũy và lịch sử sử dụng ưu đãi của khách hàng phục vụ nghiệp vụ tại quầy.}  
* [Đ3-A1, Đ3-A2] {**Theo dõi lịch đặt phòng:** Xem lịch sử dụng phòng theo ngày hoặc tháng để theo dõi tình trạng đặt phòng và chuẩn bị đón khách.}

[Đ1-D1] {Staff không được tự thay đổi quyền hạn, tạo tài khoản Admin, xóa hoặc khóa tài khoản Admin, thay đổi cấu hình phân quyền, quản lý danh mục loại phòng hoặc thông tin cơ bản của phòng và can thiệp vào dữ liệu quản trị ngoài phạm vi được cấp quyền.}

### **2.4. Admin – Quản trị viên**

Admin có quyền quản lý toàn bộ hệ thống, bao gồm:

* **Quản lý tài khoản:** [Đ1-B1, Đ1-B2, Đ1-B3, Đ1-B4] {Xem, tìm kiếm, thêm, cập nhật, xóa hoặc khóa tài khoản; phân quyền Staff, Customer, Admin và hỗ trợ đặt lại mật khẩu.}  
* **Quản lý dữ liệu:** [Đ1-C1, Đ1-C3, Đ1-D3, Đ1-E6, Đ1-B7, Đ1-B8, Đ1-B9, Đ1-B10] {Quản lý loại phòng, thông tin phòng, khách hàng, đơn đặt phòng, phiếu thuê, hóa đơn, dịch vụ và thanh toán; theo dõi tình trạng phòng và lịch sử thuê – trả.}  
* **Quản lý chính sách đặt phòng:** [Đ3-B2] {Thiết lập thời hạn giữ đơn Pending, thời hạn thanh toán tiền cọc, tỷ lệ đặt cọc và chính sách hủy phòng, hoàn tiền, NoShow.}  
* **Quản lý vệ sinh và bảo trì:** [Đ2-B2] {Theo dõi tình trạng vệ sinh, lịch sử bảo trì và các sự cố liên quan đến phòng.}  
* **Quản lý dịch vụ:** [Đ1-B7] {Thêm, cập nhật, ngừng kinh doanh các dịch vụ phát sinh và thiết lập giá dịch vụ.}  
* **Quản lý chương trình khách hàng thân thiết:** [Đ3-B2] {Thiết lập quy tắc tích điểm, điều kiện thăng hạng, tỷ lệ ưu đãi và chính sách sử dụng điểm.}  
* **Quản lý thông báo:** [Đ3-B2] {Thiết lập nội dung và loại thông báo được gửi đến khách hàng.}  
* [Đ3-A4, Đ3-A5] {**Quản lý đánh giá:** Theo dõi, kiểm duyệt và phản hồi đánh giá của khách hàng.}  
* **Thống kê:** [Đ3-B3] {Theo dõi tổng số phòng, tình trạng phòng, số lượng khách hàng, lượt đặt phòng, lượt lưu trú, doanh thu, dịch vụ được sử dụng và thống kê khách hàng theo hạng thành viên.}  
* **Toàn bộ quyền của Staff:** [Đ1-D1] {Admin có thể trực tiếp thực hiện các nghiệp vụ tiếp nhận khách, xử lý đơn đặt phòng, nhận phòng, trả phòng, thanh toán và các nghiệp vụ vận hành khác thay cho Staff.}

**Bảng phân quyền quản lý phòng và loại phòng:**

| Chức năng | Staff | Admin |
| ----- | ----- | ----- |
| [Đ1-D2] {Xem, tìm kiếm loại phòng và phòng} | Có | Có |
| [Đ1-D1] {Thêm loại phòng, phòng} | Không | Có |
| [Đ1-D1] {Cập nhật thông tin loại phòng, phòng} | Không | Có |
| [Đ1-D1] {Xóa loại phòng, phòng} | Không | Có |
| [Đ1-D2] {Cập nhật tình trạng phòng} | Có | Có |
| [Đ3-A1, Đ2-B2] {Theo dõi lịch sử sử dụng phòng} | Có | Có |

[Đ1-B5] {Mọi thao tác quản trị phải đảm bảo tính toàn vẹn và nhất quán của dữ liệu.}

## **3\. PHÂN TÍCH CHỨC NĂNG NGHIỆP VỤ**

### **3.1. Đăng ký tài khoản**

Cho phép Guest tạo tài khoản để sử dụng các chức năng dành cho Customer. Thông tin đăng ký gồm tên đăng nhập, mật khẩu, họ tên, email và số điện thoại. [Đ1-A2] {Hệ thống kiểm tra dữ liệu đầu vào, tính hợp lệ và tính duy nhất của tên đăng nhập, email} [Đ1-A3] {trước khi tạo tài khoản với quyền mặc định là Customer. Người đăng ký không được tự chọn hoặc nâng cấp lên quyền Staff/Admin. Sau khi đăng ký, hệ thống tạo hồ sơ khách hàng tương ứng để liên kết với tài khoản.}

### **3.2. Đăng nhập**

Người dùng nhập tên đăng nhập và mật khẩu. Servlet tiếp nhận yêu cầu, gọi DAO kiểm tra thông tin tài khoản trong cơ sở dữ liệu. [Đ1-A3, Đ1-A5, Đ1-B3, Đ1-B4] {Nếu hợp lệ, hệ thống tạo Session, lưu thông tin người dùng và vai trò, sau đó điều hướng đến giao diện tương ứng. Trường hợp sai thông tin, hệ thống hiển thị thông báo lỗi.} Guest có thể tiếp tục sử dụng các chức năng công khai mà không cần đăng nhập.

### **3.3. Quản lý loại phòng**

Quản lý danh mục loại phòng với các thông tin: mã loại phòng, tên loại phòng, mô tả, sức chứa tiêu chuẩn, tiện nghi và giá phòng cơ bản. [Đ1-C1, Đ1-C2] {Admin có quyền xem, tìm kiếm, thêm, cập nhật và xóa loại phòng khi loại phòng chưa được sử dụng bởi phòng nào hoặc chưa phát sinh dữ liệu liên quan.} Staff chỉ được xem và tìm kiếm thông tin loại phòng. Customer và Guest chỉ được xem thông tin loại phòng được công khai.

### **3.4. Quản lý phòng**

[Đ1-C3] {Mỗi phòng gồm các thông tin: mã phòng, số phòng, mã loại phòng, tầng, sức chứa, giá thuê, tình trạng và mô tả. Hệ thống hỗ trợ xem danh sách, chi tiết, tìm kiếm, thêm, cập nhật và xóa phòng theo điều kiện nghiệp vụ. Admin có toàn quyền quản lý dữ liệu phòng;} [Đ1-D2] {Staff chỉ được xem, tìm kiếm và cập nhật tình trạng vận hành của phòng.} Customer/Guest chỉ được xem thông tin phòng được phép công khai.

Các trạng thái phòng gồm:

* **Trống (Available):** Phòng đang ở trạng thái có thể khai thác, không có khách lưu trú và đã sẵn sàng phục vụ.  
* **Đang thuê (Occupied):** Phòng đang có khách lưu trú.  
* **Đang dọn dẹp (Cleaning):** Phòng đang vệ sinh, chưa sẵn sàng đón khách.  
* **Bảo trì (Maintenance):** Phòng tạm ngừng khai thác do cần sửa chữa hoặc kiểm tra.

[Đ1-B8, Đ1-E3] {Không được nhận phòng đối với phòng đang thuê, đang dọn dẹp hoặc bảo trì. Việc kiểm tra phòng còn khả dụng cho một khoảng thời gian đặt trước phải dựa trên lịch đặt phòng và lưu trú hiện có, không chỉ dựa vào trạng thái hiện tại của phòng.}

[Đ1-C4, Đ1-D2] {Trạng thái phòng được cập nhật theo quy trình vận hành: khi nhận phòng, hệ thống chuyển sang Occupied; khi khách trả phòng, phòng chuyển sang Cleaning; sau khi vệ sinh hoàn tất, Staff cập nhật thành Available. Nếu phát hiện hư hỏng, phòng được chuyển sang Maintenance cho đến khi đủ điều kiện khai thác trở lại.}

### **3.5. Quản lý khách hàng**

[Đ1-A4, Đ1-D3] {Thông tin khách hàng bao gồm: mã khách hàng, họ tên, ngày sinh, giới tính, số điện thoại, email, địa chỉ và số giấy tờ tùy thân. Các chức năng chính gồm xem danh sách, xem chi tiết, tìm kiếm, thêm và cập nhật thông tin khách hàng. Staff/Admin có thể tạo hồ sơ khách hàng cho khách đến trực tiếp mà không cần khách phải có tài khoản đăng nhập.}

[Đ1-D3] {Mỗi khách hàng có mã định danh duy nhất; số điện thoại và giấy tờ tùy thân phải được kiểm tra tính hợp lệ.} Hồ sơ khách hàng có thể liên kết với tài khoản Customer tương ứng. Dữ liệu khách hàng cần được bảo mật và chỉ hiển thị cho người có quyền phù hợp.

### **3.6. Quản lý đặt phòng**

[Đ1-E1, Đ1-E2] {Ghi nhận yêu cầu đặt phòng thông qua đơn đặt phòng, gồm: mã đặt phòng, mã khách hàng, loại phòng được lựa chọn, số lượng phòng, ngày đặt, ngày nhận phòng, ngày dự kiến trả phòng, số lượng khách, yêu cầu bổ sung, tổng tiền dự kiến, số tiền đặt cọc, thời hạn giữ phòng và trạng thái đơn.}

[Đ1-E1] {Customer đặt phòng theo **loại phòng và số lượng phòng**, không lựa chọn số phòng cụ thể.} Staff/Admin sẽ phân công phòng thực tế khi xác nhận hoặc trước thời điểm khách nhận phòng.

**Quy trình đặt phòng trực tuyến:**

[Đ1-E1] {Customer nhập ngày nhận phòng, ngày trả phòng, số lượng khách, số lượng phòng và ngân sách dự kiến. Hệ thống kiểm tra khả năng đáp ứng dựa trên số lượng phòng thực tế còn khả dụng theo từng loại phòng trong khoảng thời gian yêu cầu. Kết quả tìm kiếm hiển thị các loại phòng phù hợp cùng thông tin giá thuê, sức chứa, tiện nghi và số lượng phòng còn có thể đặt.} [Đ2-A6] {Hệ thống có thể sắp xếp kết quả theo mức độ phù hợp với nhu cầu, sức chứa và ngân sách của khách.}

[Đ1-E2] {Customer lựa chọn loại phòng, số lượng phòng cần đặt và nhập thông tin cá nhân, thông tin người lưu trú. Trước khi ghi nhận đơn, hệ thống kiểm tra lại khả năng đáp ứng để đảm bảo số lượng phòng vẫn còn đủ.}

[Đ1-E2, Đ1-E4, Đ1-E7, Đ1-E8, Đ2-A5] {Nếu đáp ứng đủ điều kiện, hệ thống tạo đơn đặt phòng với trạng thái **Chờ xác nhận (Pending)** và tạm giữ số lượng phòng tương ứng trong **15 phút**. Trong thời gian này, Customer cần hoàn tất bước gửi yêu cầu và thực hiện đặt cọc theo hướng dẫn của khách sạn nếu đơn được chấp nhận. Staff/Admin tiếp nhận, kiểm tra thông tin và xác nhận hoặc từ chối đơn. Nếu hết thời hạn giữ chỗ mà đơn chưa được xác nhận hoặc không đáp ứng điều kiện đặt cọc, hệ thống tự động chuyển đơn sang trạng thái hết hiệu lực và giải phóng số lượng phòng đã giữ.}

[Đ2-A2, Đ2-A3] {Sau khi đơn được xác nhận, Customer thực hiện đặt cọc theo chính sách của khách sạn. Đơn chỉ được xem là hoàn tất điều kiện giữ chỗ khi tiền cọc được ghi nhận hợp lệ. Customer có thể theo dõi trạng thái đơn, thông tin đặt cọc, thời hạn thanh toán và thực hiện yêu cầu hủy theo chính sách của khách sạn.}

**Quy trình đặt phòng tại quầy:**

[Đ1-E9] {Khi khách đến trực tiếp, Staff/Admin tiếp nhận yêu cầu về ngày nhận phòng, ngày trả phòng và số lượng khách. Nhân viên nhập thông tin vào hệ thống để kiểm tra khả năng đáp ứng của các loại phòng trong khoảng thời gian khách yêu cầu. Hệ thống hiển thị danh sách loại phòng còn khả dụng và số lượng phòng có thể đặt để nhân viên tư vấn, lựa chọn phương án phù hợp với nhu cầu của khách.}

[Đ1-E9] {Sau khi khách đồng ý, Staff/Admin tìm kiếm hồ sơ khách hàng đã tồn tại hoặc tạo hồ sơ khách hàng mới, nhập thông tin đặt phòng và xác nhận đơn. Nếu đáp ứng đủ điều kiện, hệ thống tạo đơn với trạng thái **Đã xác nhận (Confirmed)**.} [Đ2-A2] {Tiền cọc được ghi nhận theo chính sách của khách sạn.} [Đ1-E9, Đ1-B8] {Nếu khách nhận phòng ngay, Staff/Admin tiếp tục thực hiện thủ tục nhận phòng, phân công phòng thực tế và cập nhật trạng thái đơn thành **Đã nhận phòng (CheckedIn)**.}

**Quy trình đặt cọc:**

[Đ1-E1] {Khách sạn áp dụng mức đặt cọc mặc định là **20% tổng tiền phòng dự kiến** để đảm bảo việc giữ chỗ.} [Đ2-A2] {Khi đơn được xác nhận, hệ thống tính số tiền cọc cần thanh toán và ghi nhận thời hạn thanh toán. Customer có thể thanh toán bằng phương thức được khách sạn hỗ trợ; Staff/Admin kiểm tra và xác nhận giao dịch trước khi ghi nhận tiền cọc thành công.}

[Đ2-A2, Đ2-A5] {Nếu khách không thanh toán tiền cọc trong thời hạn quy định, đơn có thể bị hủy theo chính sách của khách sạn và số lượng phòng được giải phóng.} [Đ2-A2] {Đối với khách đặt phòng trực tiếp tại quầy, Staff/Admin có thể ghi nhận tiền cọc ngay tại thời điểm tạo đơn.}

[Đ1-B9, Đ2-A2] {Tiền cọc được ghi nhận là một khoản thanh toán trước và được trừ vào tổng số tiền khách cần thanh toán khi trả phòng.} [Đ2-A3, Đ2-A4] {Nếu phát sinh hủy phòng hoặc NoShow, khoản tiền cọc được xử lý theo chính sách tương ứng.}

**Chính sách hủy phòng và NoShow:**

[Đ2-A3] {Customer có thể gửi yêu cầu hủy đơn trước thời điểm nhận phòng. Hệ thống căn cứ vào thời điểm hủy so với ngày nhận phòng để xác định mức hoàn tiền cọc:}

| Thời điểm hủy | Chính sách hoàn tiền cọc |
| ----- | ----- |
| [Đ2-A3] {Trước ngày nhận phòng từ 3 ngày trở lên} | [Đ2-A3] {Hoàn 100% tiền cọc} |
| [Đ2-A3] {Trước ngày nhận phòng từ 1–2 ngày} | [Đ2-A3] {Hoàn 50% tiền cọc} |
| [Đ2-A3] {Trong ngày nhận phòng} | [Đ2-A3] {Không hoàn tiền cọc} |
| [Đ2-A4] {Khách không đến nhận phòng (NoShow)} | [Đ2-A4] {Không hoàn tiền cọc, trừ trường hợp được Admin chấp thuận ngoại lệ} |

[Đ2-A3] {Khi nhận yêu cầu hủy, hệ thống tính số tiền được hoàn và số tiền bị khấu trừ theo chính sách. Staff/Admin kiểm tra và xác nhận việc hoàn tiền hoặc ghi nhận khoản tiền bị khấu trừ. Sau khi xử lý hủy thành công, đơn chuyển sang trạng thái Cancelled và số lượng phòng được giải phóng.}

[Đ2-A4] {Đối với trường hợp khách không đến nhận phòng trong ngày dự kiến, Staff/Admin xác nhận NoShow sau thời hạn chờ nhận phòng do khách sạn quy định. Hệ thống xử lý tiền cọc theo chính sách NoShow và giải phóng số lượng phòng tương ứng.}

**Quy trình nhận phòng và trả phòng:**

[Đ1-B8] {Khi khách đến khách sạn, Staff/Admin tìm kiếm đơn đặt phòng đã được xác nhận, kiểm tra thông tin khách hàng, tình trạng đặt cọc và tiến hành thủ tục nhận phòng. Hệ thống ghi nhận phòng thực tế được phân công, tạo phiếu thuê/lưu trú và cập nhật trạng thái đơn thành **Đã nhận phòng (CheckedIn)**.}

[Đ1-B9, Đ1-B10] {Khi khách trả phòng, Staff/Admin ghi nhận ngày trả phòng thực tế, kiểm tra thời gian lưu trú, tổng hợp tiền phòng và dịch vụ phát sinh, tính chi phí, trừ khoản tiền cọc} và các khoản đã thanh toán trước đó. [Đ1-B9, Đ1-B10] {Hệ thống cập nhật lượt lưu trú thành **Đã trả phòng (CheckedOut)**, đơn đặt phòng thành **Hoàn tất (Completed)** và chuyển phòng sang trạng thái **Đang dọn dẹp (Cleaning)**. Việc hoàn tất lưu trú không phụ thuộc vào việc khách đã thanh toán đủ hay chưa; trạng thái thanh toán được quản lý riêng.}

**Trạng thái đơn đặt phòng:**

* **Chờ xác nhận (Pending):** [Đ1-E2] {Đơn đã được gửi và đang chờ Staff/Admin xác nhận. Số lượng phòng tương ứng được tạm giữ trong thời hạn quy định.}  
* **Đã xác nhận (Confirmed):** [Đ1-E7, Đ1-E9] {Đơn đã được khách sạn xác nhận, số lượng phòng tương ứng được ghi nhận trong lịch đặt phòng.} Đơn cần đáp ứng điều kiện đặt cọc theo chính sách.  
* **Bị từ chối (Rejected):** [Đ1-E8] {Đơn không được khách sạn chấp nhận. Số lượng phòng đã tạm giữ được giải phóng.}  
* **Đã hủy (Cancelled):** [Đ1-E8] {Đơn đã bị Customer hoặc Staff/Admin hủy theo chính sách của khách sạn.} [Đ2-A3] {Tiền cọc được xử lý theo quy định và số lượng phòng được giải phóng nếu chưa phát sinh lượt lưu trú.}  
* **Đã nhận phòng (CheckedIn):** [Đ1-B8] {Khách đã đến khách sạn, hoàn tất thủ tục nhận phòng và được phân công phòng thực tế.}  
* **Hoàn tất (Completed):** [Đ1-B9, Đ1-B10] {Khách đã trả phòng và kết thúc lượt lưu trú. Trạng thái này không đồng nghĩa với việc hóa đơn đã được thanh toán đầy đủ.}  
* **Không đến (NoShow):** [Đ2-A4] {Khách không đến nhận phòng theo thời hạn quy định. Đơn được xử lý theo chính sách NoShow và phòng được giải phóng sau khi hoàn tất xử lý.}  
* **Hết hiệu lực (Expired):** [Đ1-E4, Đ1-E7, Đ2-A5] {Đơn Pending đã hết thời hạn giữ chỗ mà chưa được xác nhận hoặc chưa đáp ứng điều kiện cần thiết. Số lượng phòng được giải phóng.}

**Quy tắc nghiệp vụ:**

* [Đ1-E1] {Ngày trả phòng phải sau ngày nhận phòng.}  
* [Đ1-E1] {Khách hàng chỉ được lựa chọn loại phòng có đủ số lượng phòng khả dụng trong toàn bộ khoảng thời gian lưu trú.}  
* [Đ1-E1] {Customer đặt phòng theo loại phòng và số lượng phòng; việc phân công số phòng cụ thể do Staff/Admin thực hiện, thông thường tại thời điểm nhận phòng.}  
* [Đ1-B8, Đ2-B3] {Một phòng thực tế không được phân công cho nhiều đơn đặt phòng hoặc lượt lưu trú có thời gian hiệu lực trùng nhau.}  
* [Đ1-E3] {Khi kiểm tra khả năng đáp ứng, hệ thống phải xét các đơn Pending còn thời hạn giữ phòng, các đơn Confirmed đã đáp ứng điều kiện giữ chỗ và các lượt lưu trú CheckedIn có khoảng thời gian giao nhau với thời gian khách yêu cầu.}  
* [Đ1-E4, Đ1-E8] {Không tính các đơn Rejected, Cancelled, NoShow đã được xử lý giải phóng phòng, các đơn Expired và các đơn Pending đã hết thời hạn giữ phòng.}  
* [Đ1-B9] {Đơn Completed không tiếp tục chiếm tồn kho phòng trong các khoảng thời gian tương lai.}  
* [Đ1-E3, Đ1-E7] {Hệ thống phải kiểm tra lại số lượng phòng khả dụng tại thời điểm tạo và xác nhận đơn, đồng thời thực hiện thao tác giữ phòng một cách nhất quán để tránh tình trạng đặt vượt số lượng phòng thực tế.}  
* [Đ1-E3] {Khi hai khách hàng gửi yêu cầu đặt cùng một loại phòng trong thời gian gần như đồng thời, hệ thống phải đảm bảo chỉ giao dịch đáp ứng đủ số lượng phòng mới được ghi nhận thành công. Việc kiểm tra và giữ phòng cần được thực hiện trong cùng một giao dịch xử lý dữ liệu để tránh đặt trùng.}  
* [Đ1-E4, Đ1-E8, Đ2-A4, Đ2-A5] {Việc hủy đơn, từ chối đơn, hết hiệu lực hoặc xử lý NoShow phải cập nhật tồn kho phòng tương ứng, đảm bảo phòng có thể được đặt lại khi đủ điều kiện.}  
* [Đ1-E3] {Phòng đang bảo trì, đang dọn dẹp hoặc không đủ điều kiện phục vụ không được tính vào số lượng phòng khả dụng.}  
* [Đ2-A2] {Tiền cọc phải được ghi nhận thành một giao dịch thanh toán riêng, có số tiền, thời gian, phương thức và trạng thái giao dịch.}  
* [Đ2-A3] {Khi hủy phòng, hệ thống phải xác định số tiền được hoàn và số tiền bị khấu trừ dựa trên chính sách tại thời điểm hủy.}  
* [Đ1-E7, Đ1-E8, Đ2-A2, Đ1-B8] {Việc cập nhật trạng thái đơn đặt phòng, tiền cọc và tình trạng phòng thực tế phải tuân thủ đúng quy trình nghiệp vụ, tránh làm sai lệch dữ liệu giữa các chức năng.}

### **3.7. Quản lý thuê phòng và nhận phòng**

[Đ1-B8] {Ghi nhận quá trình khách bắt đầu lưu trú thông qua phiếu thuê/lưu trú, gồm: mã phiếu thuê, mã đặt phòng (nếu có), mã khách hàng, mã phòng thực tế, ngày nhận phòng thực tế, ngày dự kiến trả phòng và trạng thái lưu trú.}

[Đ1-B8] {**Quy trình thực hiện:** Staff/Admin tìm kiếm đơn đặt phòng đã xác nhận hoặc tiếp nhận khách đến trực tiếp, kiểm tra thông tin khách hàng, tình trạng đặt cọc và phòng. Sau đó thực hiện thủ tục nhận phòng, phân công phòng thực tế và tạo phiếu thuê/lưu trú. Hệ thống cập nhật trạng thái đơn đặt phòng thành **Đã nhận phòng (CheckedIn)** và trạng thái phòng thành **Đang thuê (Occupied)**.}`

[Đ1-B8] {Chỉ được nhận phòng khi đơn đã được xác nhận hoặc khi khách đặt trực tiếp tại quầy và phòng đáp ứng điều kiện sử dụng. Không cho phép một phòng có nhiều lượt lưu trú trùng thời gian.}

**Quản lý nâng cấp phòng (Room Upgrade):**

[Đ2-B3] {Trong thời gian nhận phòng hoặc lưu trú, khách có thể yêu cầu chuyển sang phòng có loại cao cấp hơn nếu khách sạn còn phòng đáp ứng. Staff/Admin kiểm tra tình trạng phòng, khả năng đáp ứng trong khoảng thời gian lưu trú còn lại và sự đồng ý của khách trước khi thực hiện đổi phòng.}

[Đ2-B3] {Nếu phòng mới có giá cao hơn, hệ thống tính phần chênh lệch giá dựa trên thời gian lưu trú còn lại hoặc quy tắc tính giá do khách sạn quy định. Nếu phòng mới có giá thấp hơn, phần chênh lệch được xử lý theo chính sách của khách sạn. Hệ thống ghi nhận phòng cũ, phòng mới, thời điểm đổi, lý do đổi và phần chênh lệch chi phí.}

[Đ2-B3] {Sau khi đổi phòng thành công, hệ thống cập nhật phòng mới cho lượt lưu trú, chuyển phòng cũ sang trạng thái phù hợp và đảm bảo lịch sử sử dụng của cả hai phòng không bị trùng lặp.}

### **3.8. Quản lý trả phòng và thanh toán**

[Đ1-B9, Đ1-B10, Đ3-B1] {Ghi nhận quá trình khách kết thúc lưu trú với các thông tin: mã phiếu thuê, mã phòng, mã khách hàng, ngày trả phòng thực tế, số ngày thuê, tiền phòng, chi phí dịch vụ phát sinh, phụ phí (nếu có), ưu đãi, tiền cọc đã thanh toán, các khoản đã thanh toán trước đó, tổng tiền cần thanh toán và trạng thái thanh toán.}

[Đ1-B9, Đ3-B1] {**Quy trình thực hiện:** Staff/Admin tìm kiếm phiếu thuê đang hoạt động, kiểm tra thông tin lưu trú, xác nhận trả phòng và tổng hợp các khoản chi phí. Hệ thống tính tiền phòng, cộng chi phí dịch vụ phát sinh và phụ phí hợp lệ, áp dụng ưu đãi thành viên và điểm tích lũy nếu có. Sau đó, hệ thống trừ tiền cọc và các khoản thanh toán trước đó để xác định số tiền còn phải thanh toán.}

[Đ1-B9, Đ1-B10] {Sau khi xác nhận trả phòng, hệ thống cập nhật phiếu thuê thành **Đã trả phòng (CheckedOut)**, đơn đặt phòng thành **Hoàn tất (Completed)** và chuyển trạng thái phòng thành **Đang dọn dẹp (Cleaning)**. Việc trả phòng không bắt buộc khách phải thanh toán đủ ngay tại thời điểm đó. Nếu còn khoản phải thu, hóa đơn tiếp tục được ghi nhận ở trạng thái Chưa thanh toán hoặc Thanh toán một phần để Staff/Admin theo dõi và xử lý.}

**Trạng thái thanh toán:**

* **Chưa thanh toán (Unpaid):** [Đ1-B10] {Khách chưa thanh toán khoản tiền nào cho hóa đơn.}  
* **Thanh toán một phần (PartiallyPaid):** [Đ1-B10] {Khách đã thanh toán một phần, bao gồm tiền cọc hoặc các khoản thanh toán trước đó, nhưng vẫn còn số dư phải trả.}  
* **Đã thanh toán (Paid):** [Đ1-B10] {Khách đã thanh toán đầy đủ số tiền cần thanh toán.}  
* **Hoàn tiền (Refunded):** [Đ1-B10, Đ2-A3, Đ2-A4] {Giao dịch hoàn tiền đã được thực hiện theo chính sách hủy phòng hoặc điều chỉnh thanh toán. Trường hợp chỉ hoàn một phần, hệ thống cần ghi nhận số tiền hoàn thực tế trong lịch sử giao dịch.}

**Quản lý dịch vụ phát sinh trong thời gian lưu trú:**

[Đ1-B7] {Khách có thể sử dụng thêm các dịch vụ của khách sạn như giặt ủi, ăn sáng, minibar, thuê xe hoặc đưa đón sân bay. Mỗi dịch vụ có thông tin gồm mã dịch vụ, tên dịch vụ, mô tả, đơn giá và trạng thái kinh doanh.}

[Đ2-B1] {Trong thời gian khách lưu trú, Staff/Admin ghi nhận dịch vụ khách sử dụng, số lượng, thời điểm sử dụng và chi phí tương ứng vào phiếu thuê/lưu trú. Hệ thống tính thành tiền dựa trên đơn giá và số lượng dịch vụ. Khi trả phòng, tổng chi phí dịch vụ được cộng vào hóa đơn cùng với tiền phòng và các phụ phí khác.}

[Đ2-B1] {Customer có thể xem danh sách dịch vụ đã sử dụng và chi phí tương ứng trong hóa đơn.} [Đ1-B7] {Admin có quyền thêm, cập nhật hoặc ngừng kinh doanh dịch vụ; Staff chỉ được tra cứu dịch vụ và ghi nhận dịch vụ phát sinh cho khách.}

**Quản lý vệ sinh và bảo trì phòng:**

[Đ1-B9, Đ2-B2] {Sau khi khách trả phòng, hệ thống chuyển trạng thái phòng sang **Đang dọn dẹp (Cleaning)** và ghi nhận công việc cần thực hiện. Staff tiếp nhận công việc, thực hiện vệ sinh và cập nhật kết quả sau khi hoàn tất.}

[Đ2-B2] {Nếu phát hiện hư hỏng hoặc sự cố, Staff ghi nhận nội dung, thời điểm phát hiện và chuyển phòng sang **Bảo trì (Maintenance)**. Phòng đang bảo trì không được tính vào số lượng phòng có thể đặt. Sau khi sửa chữa và kiểm tra hoàn tất, Staff cập nhật trạng thái phòng về Trống (Available) nếu phòng đã đủ điều kiện khai thác.}

[Đ2-B2] {Hệ thống lưu lịch sử vệ sinh, bảo trì và các sự cố của từng phòng để Staff/Admin theo dõi tình trạng vận hành.}

**Quy tắc nghiệp vụ:**

* [Đ1-B9] {Chỉ được trả phòng đối với lượt lưu trú đang hoạt động; không cho phép trả phòng hai lần} hoặc ghi nhận ngày trả trước ngày nhận.  
* [Đ1-B9, Đ1-B10] {Việc xác nhận trả phòng và cập nhật trạng thái lưu trú phải độc lập với trạng thái thanh toán.}  
* [Đ1-B9] {Tiền cọc} và các khoản thanh toán trước đó [Đ1-B9] {phải được trừ vào số tiền khách còn phải thanh toán.}  
* [Đ1-B10, Đ2-A2, Đ2-A3, Đ2-A4] {Mọi khoản thanh toán và hoàn tiền phải được ghi nhận thành giao dịch riêng, có số tiền, thời gian, phương thức và trạng thái.}  
* [Đ2-B1] {Dịch vụ phát sinh phải được gắn với đúng lượt lưu trú và được tổng hợp vào hóa đơn.}  
* [Đ1-B9, Đ2-B2] {Sau khi trả phòng, phòng chuyển sang Cleaning; chỉ được chuyển sang Available khi vệ sinh hoàn tất và phòng không cần bảo trì.}  
* [Đ1-B9, Đ1-B10] {Việc cập nhật phiếu thuê, hóa đơn, dịch vụ, thanh toán và trạng thái phòng phải đảm bảo tính nhất quán dữ liệu.}

### **3.9. Quản lý chương trình khách hàng thân thiết**

[Đ3-B1] {Hệ thống triển khai chương trình khách hàng thân thiết dành cho Customer nhằm khuyến khích khách hàng quay lại sử dụng dịch vụ. Mỗi khách hàng có thông tin hạng thành viên, tổng chi tiêu hợp lệ trong năm, điểm hiện có và lịch sử tích điểm/đổi điểm.}

**Quy tắc thăng hạng:** Hạng thành viên được xác định dựa trên tổng chi tiêu hợp lệ trong năm dương lịch. Hệ thống gồm bốn hạng với điều kiện và ưu đãi như sau:

| Hạng thành viên | Điều kiện chi tiêu trong năm | Ưu đãi giảm giá |
| ----- | ----- | ----- |
| [Đ3-B1] {Member} | [Đ3-B1] {Dưới 5.000.000 VNĐ} | [Đ3-B1] {0%} |
| [Đ3-B1] {Silver} | [Đ3-B1] {Từ 5.000.000 VNĐ} | [Đ3-B1] {5%} |
| [Đ3-B1] {Gold} | [Đ3-B1] {Từ 15.000.000 VNĐ} | [Đ3-B1] {7%} |
| [Đ3-B1] {Platinum} | [Đ3-B1] {Từ 30.000.000 VNĐ} | [Đ3-B1] {10%} |

[Đ3-B1] {Hệ thống tự động cập nhật hạng thành viên khi khách hàng đạt điều kiện tương ứng. Tổng chi tiêu được tính theo năm dương lịch. Hạng thành viên đạt được trong năm hiện tại có hiệu lực trong năm kế tiếp. Cuối mỗi năm, hệ thống tổng kết chi tiêu hợp lệ để xác định hạng thành viên cho năm tiếp theo. Quy tắc này tránh việc khách hàng vừa đạt hạng cao vào cuối năm nhưng bị giảm hạng ngay khi chuyển sang năm mới.}

**Quy tắc tích lũy và sử dụng điểm:** [Đ3-B1] {Customer được cộng 1 điểm cho mỗi 10.000 VNĐ chi tiêu thực tế đủ điều kiện sau khi áp dụng ưu đãi thành viên và các khoản giảm giá khác. Điểm chỉ được cộng sau khi khách hàng hoàn tất trả phòng và thanh toán đầy đủ. Customer có thể sử dụng điểm để giảm giá hóa đơn theo tỷ lệ quy đổi 100 điểm \= 10.000 VNĐ. Số điểm sử dụng không được vượt quá số điểm hiện có và mức giảm từ điểm không vượt quá 10% tiền phòng. Điểm đã sử dụng sẽ bị trừ khỏi tài khoản và không được tích lũy lại trên phần giá trị đã thanh toán bằng điểm.}

**Nguyên tắc áp dụng ưu đãi:** [Đ3-B1] {Khi thanh toán, hệ thống áp dụng giảm giá theo hạng thành viên trước, sau đó cho phép Customer sử dụng điểm để giảm thêm trên hóa đơn. Hai hình thức ưu đãi được phép áp dụng đồng thời nhưng phải tuân thủ giới hạn giảm giá và số điểm hiện có. Tiền cọc không được tính là chi tiêu tích điểm tại thời điểm đặt phòng; hệ thống chỉ tính điểm dựa trên phần chi tiêu thực tế đủ điều kiện sau khi hoàn tất thanh toán. Phần giá trị được thanh toán bằng điểm không được tính vào chi tiêu tích lũy hoặc điểm thưởng.}

Quy trình tính ưu đãi:

1. [Đ3-B1] {Tính tổng tiền phòng và dịch vụ phát sinh đủ điều kiện.}  
2. [Đ3-B1] {Áp dụng giảm giá theo hạng thành viên.}  
3. [Đ3-B1] {Customer chọn số điểm muốn sử dụng để giảm thêm.}  
4. [Đ3-B1] {Trừ các khoản đã thanh toán trước đó, bao gồm tiền cọc.}  
5. [Đ3-B1] {Tính số tiền cuối cùng cần thanh toán.}  
6. [Đ3-B1] {Sau khi khách hàng thanh toán đầy đủ, hệ thống cộng điểm dựa trên số tiền thực tế đủ điều kiện tích điểm và cập nhật tổng chi tiêu trong năm.}

[Đ3-B1] {Customer được xem hạng thành viên, điểm hiện có, lịch sử tích điểm và đổi điểm. Staff/Admin được tra cứu thông tin thành viên để áp dụng ưu đãi tại quầy;} [Đ3-B2] {Admin có quyền thiết lập và cập nhật quy tắc tích điểm, điều kiện thăng hạng, tỷ lệ giảm giá và quy đổi điểm.}

### **3.10. Quản lý thông báo**

[Đ2-A1] {Hệ thống cung cấp chức năng thông báo để Customer nắm bắt kịp thời trạng thái đơn đặt phòng và các thông tin liên quan đến quá trình lưu trú.}

Các loại thông báo gồm:

* **Thông báo đặt phòng:** [Đ2-A1] {Gửi thông báo khi đơn được tạo, xác nhận, từ chối, hủy hoặc hết hiệu lực.}  
* **Thông báo đặt cọc:** [Đ2-A1] {Thông báo số tiền cọc cần thanh toán, thời hạn thanh toán và kết quả xác nhận giao dịch.}  
* **Thông báo nhận phòng:** [Đ2-A1] {Nhắc khách về ngày nhận phòng sắp tới và thông tin đặt phòng.}  
* **Thông báo hủy và hoàn tiền:** [Đ2-A1] {Thông báo kết quả xử lý yêu cầu hủy, số tiền được hoàn hoặc khoản tiền bị khấu trừ.}  
* **Thông báo thành viên:** [Đ2-A1, Đ3-B1] {Thông báo khi khách hàng đạt hạng thành viên mới hoặc có thay đổi về điểm tích lũy.}

[Đ2-A1] {Thông báo được hiển thị trên website thông qua tài khoản Customer. Hệ thống lưu nội dung, thời gian tạo, trạng thái đã đọc/chưa đọc và tài khoản nhận thông báo. Trong phạm vi đồ án, có thể triển khai thông báo nội bộ trên website mà chưa cần tích hợp SMS hoặc email thực tế.}

### **3.11. Quản lý lịch đặt phòng dạng Calendar**

[Đ3-A1] {Hệ thống cung cấp giao diện lịch đặt phòng để Staff/Admin theo dõi tình trạng sử dụng phòng theo ngày hoặc tháng.}

[Đ3-A1] {Mỗi phòng được hiển thị tương ứng với một dòng trên lịch. Các khoảng thời gian có đơn đặt phòng hoặc lượt lưu trú được biểu diễn theo thời gian nhận và trả phòng. Hệ thống phân biệt các trạng thái Pending, Confirmed và CheckedIn bằng cách hiển thị màu sắc hoặc ký hiệu khác nhau.}

[Đ3-A2] {Staff/Admin có thể xem chi tiết đơn đặt phòng khi lựa chọn một khoảng thời gian trên lịch, theo dõi các phòng sắp có khách nhận, kiểm tra lịch sử sử dụng và phát hiện nguy cơ đặt trùng. Lịch đặt phòng sử dụng cùng nguồn dữ liệu với chức năng quản lý đặt phòng, đảm bảo thông tin hiển thị được cập nhật thống nhất khi đơn thay đổi trạng thái.}

### **3.12. Đề xuất phòng phù hợp**

[Đ2-A6] {Hệ thống hỗ trợ Customer tìm kiếm và đề xuất loại phòng phù hợp với nhu cầu lưu trú. Customer nhập các tiêu chí như ngày nhận phòng, ngày trả phòng, số lượng khách, số lượng phòng và ngân sách dự kiến.}

[Đ2-A6] {Hệ thống lọc các loại phòng đáp ứng điều kiện về sức chứa, giá và số lượng phòng còn khả dụng trong toàn bộ khoảng thời gian yêu cầu. Sau đó, kết quả có thể được sắp xếp theo:}

* [Đ2-A6] {Giá phòng từ thấp đến cao.}  
* [Đ2-A6] {Mức độ phù hợp với số lượng khách và sức chứa.}  
* [Đ2-A6] {Tiện nghi và đặc điểm của loại phòng.}  
* [Đ2-A6] {Mức độ phù hợp với ngân sách của khách hàng.}

[Đ2-A6] {Chức năng này sử dụng thuật toán lọc và xếp hạng dựa trên các tiêu chí do Customer lựa chọn, không yêu cầu tích hợp trí tuệ nhân tạo. Hệ thống chỉ đề xuất các loại phòng thực sự đáp ứng điều kiện đặt phòng tại thời điểm tìm kiếm.}

### **3.13. Quản lý đánh giá và phản hồi**

[Đ3-A3] {Sau khi hoàn tất lưu trú, Customer có thể gửi đánh giá về trải nghiệm sử dụng dịch vụ của khách sạn. Nội dung đánh giá gồm số sao và nhận xét bằng văn bản.}

[Đ3-A3, Đ3-A4, Đ3-A5] {Mỗi lượt lưu trú chỉ được đánh giá một lần và chỉ được đánh giá khi đã hoàn tất. Customer có thể xem lại đánh giá của mình và phản hồi từ khách sạn. Staff/Admin được xem các đánh giá và có thể gửi phản hồi theo phạm vi quyền hạn. Admin có quyền quản lý, kiểm duyệt các đánh giá không phù hợp theo quy định của hệ thống.}

[Đ3-A6] {Hệ thống có thể tổng hợp điểm đánh giá trung bình để hiển thị trên trang thông tin khách sạn hoặc loại phòng, hỗ trợ khách hàng tham khảo trước khi đặt phòng.}

### **3.14. Tìm kiếm thông tin**

Hệ thống hỗ trợ tìm kiếm theo các tiêu chí:

* **Phòng:** [Đ1-D2] {Mã/số phòng, loại phòng, sức chứa, tình trạng và thời gian còn khả dụng.}  
* **Loại phòng:** [Đ1-C1] {Mã hoặc tên loại phòng.}  
* **Khách hàng:** [Đ1-D3] {Mã, họ tên, số điện thoại.}  
* **Đơn đặt phòng:** [Đ1-E6] {Mã đơn, khách hàng, thời gian lưu trú, trạng thái.}  
* **Phiếu thuê:** [Đ1-B8] {Mã phiếu, khách hàng, phòng, trạng thái lưu trú.}  
* **Dịch vụ:** [Đ1-B7] {Mã dịch vụ, tên dịch vụ, trạng thái kinh doanh.}  
* **Hóa đơn và thanh toán:** [Đ1-B10] {Mã hóa đơn, khách hàng, trạng thái thanh toán, thời gian giao dịch.}  
* **Đánh giá:** [Đ3-A4] {Khách hàng, số sao, nội dung và thời gian đánh giá.}  
* **Tài khoản:** [Đ1-B1] {Tên đăng nhập, vai trò.}  
* **Khách hàng thân thiết:** [Đ3-B1] {Mã khách hàng, hạng thành viên, điểm tích lũy.}

[Đ1-E5] {Kết quả tìm kiếm được giới hạn theo quyền truy cập của từng nhóm người dùng. Customer chỉ được tìm kiếm và xem dữ liệu thuộc tài khoản của mình đối với các thông tin cá nhân, đơn đặt phòng, hóa đơn và giao dịch.}

## **4\. QUY TRÌNH NGHIỆP VỤ TỔNG THỂ**

### **4.1. Quy trình đăng nhập và phân quyền**

[Đ1-A1, Đ1-A3, Đ1-B3] {Người dùng truy cập website, nhập tên đăng nhập và mật khẩu. Hệ thống xác thực thông tin, tạo Session và xác định vai trò nếu đăng nhập thành công, sau đó điều hướng đến giao diện phù hợp: Guest truy cập các chức năng công khai; Customer truy cập chức năng đặt phòng và quản lý thông tin cá nhân; Staff truy cập trang quản lý nghiệp vụ; Admin truy cập trang quản trị và có toàn bộ quyền của Staff. Nếu thông tin không hợp lệ, hệ thống thông báo lỗi.}

### **4.2. Quy trình đặt phòng trực tuyến**

[Đ1-E1, Đ2-A6] {Customer tìm kiếm loại phòng theo ngày nhận – trả phòng, số lượng khách và ngân sách. Hệ thống kiểm tra khả năng đáp ứng, lọc và đề xuất các loại phòng phù hợp. Customer lựa chọn loại phòng, nhập thông tin và gửi yêu cầu.}

[Đ1-E2, Đ1-E7, Đ1-E8, Đ2-A2, Đ2-A5] {Hệ thống kiểm tra lại số lượng phòng khả dụng và tạo đơn ở trạng thái Pending, tạm giữ số lượng phòng tương ứng trong 15 phút. Staff/Admin tiếp nhận đơn, kiểm tra thông tin và xác nhận hoặc từ chối. Khi đơn được xác nhận, Customer thực hiện đặt cọc theo chính sách của khách sạn. Nếu quá thời hạn giữ chỗ hoặc không đáp ứng điều kiện đặt cọc, đơn được xử lý hết hiệu lực hoặc hủy theo quy định và số lượng phòng được giải phóng.}

[Đ2-A2, Đ2-A3, Đ1-B8] {Customer có thể theo dõi trạng thái đơn, tiền cọc và thực hiện hủy đơn theo chính sách. Khi khách đến nhận phòng, Staff/Admin phân công phòng thực tế và tạo phiếu thuê/lưu trú.}

### **4.3. Quy trình đặt phòng tại quầy**

[Đ1-E9, Đ2-A2] {Khách đến trực tiếp tại khách sạn. Staff/Admin tiếp nhận yêu cầu, kiểm tra loại phòng còn khả dụng, tìm kiếm hoặc tạo hồ sơ khách hàng, nhập thông tin đặt phòng và xác nhận đơn. Tiền cọc được ghi nhận theo chính sách của khách sạn.} [Đ1-E9, Đ1-B8] {Nếu khách nhận phòng ngay, Staff/Admin thực hiện thủ tục nhận phòng, phân công phòng thực tế và tạo phiếu thuê/lưu trú tương ứng.}

### **4.4. Quy trình nhận phòng, trả phòng và dịch vụ phát sinh**

[Đ1-B8] {Khi khách đến nhận phòng, Staff/Admin kiểm tra đơn đã xác nhận hoặc thông tin đặt phòng tại quầy, xác nhận khách và phòng, sau đó tạo phiếu thuê/lưu trú và cập nhật trạng thái phòng thành Occupied.}

[Đ2-B1, Đ2-B3] {Trong thời gian lưu trú, nếu khách sử dụng thêm dịch vụ, Staff/Admin ghi nhận tên dịch vụ, số lượng và chi phí vào phiếu thuê. Nếu khách yêu cầu nâng cấp phòng, Staff/Admin kiểm tra khả năng đáp ứng, tính phần chênh lệch giá và cập nhật phòng thực tế sau khi khách đồng ý.}

[Đ1-B9, Đ1-B10, Đ3-B1] {Khi khách trả phòng, Staff/Admin kiểm tra thông tin lưu trú, ghi nhận ngày trả thực tế, tổng hợp tiền phòng và dịch vụ phát sinh, áp dụng ưu đãi hợp lệ, trừ tiền cọc và các khoản đã thanh toán trước đó, sau đó lập hóa đơn. Hệ thống cập nhật trạng thái lưu trú thành CheckedOut và đơn đặt phòng thành Completed. Trạng thái thanh toán được quản lý độc lập, có thể là Unpaid, PartiallyPaid hoặc Paid. Phòng sau khi trả khách chuyển sang Cleaning để nhân viên vệ sinh và cập nhật trạng thái khi hoàn tất.}

### **4.5. Quy trình vệ sinh và bảo trì phòng**

[Đ1-B9, Đ2-B2] {Sau khi khách trả phòng, hệ thống chuyển phòng sang trạng thái Cleaning. Staff tiếp nhận công việc, thực hiện vệ sinh và cập nhật trạng thái khi hoàn tất. Nếu phát hiện hư hỏng, Staff ghi nhận sự cố và chuyển phòng sang Maintenance. Sau khi sửa chữa, kiểm tra và xác nhận phòng đủ điều kiện khai thác, Staff cập nhật trạng thái về Available. Admin có thể theo dõi lịch sử vệ sinh, bảo trì và tình trạng của toàn bộ phòng.}

### **4.6. Quy trình xử lý hủy phòng và NoShow**

[Đ2-A3] {Khi Customer gửi yêu cầu hủy, hệ thống kiểm tra thời điểm hủy so với ngày nhận phòng, xác định số tiền cọc được hoàn và số tiền bị khấu trừ theo chính sách. Staff/Admin kiểm tra và xác nhận xử lý hoàn tiền hoặc khấu trừ. Sau khi hoàn tất, đơn chuyển sang Cancelled và số lượng phòng được giải phóng.}

[Đ2-A4] {Nếu khách không đến nhận phòng theo thời hạn quy định, Staff/Admin xác nhận NoShow. Hệ thống xử lý tiền cọc theo chính sách NoShow, cập nhật trạng thái đơn và giải phóng số lượng phòng tương ứng.}

### **4.7. Quy trình tích điểm và thăng hạng thành viên**

[Đ3-B1] {Sau khi khách hàng hoàn tất trả phòng và thanh toán đầy đủ, hệ thống tính điểm dựa trên số tiền thực tế đủ điều kiện tích lũy, cập nhật điểm vào tài khoản Customer và cộng chi tiêu hợp lệ trong năm. Nếu đạt ngưỡng mới, hệ thống tự động cập nhật hạng thành viên theo quy tắc áp dụng cho năm tiếp theo. Customer có thể sử dụng điểm tích lũy để giảm giá hóa đơn theo quy định.}

### **4.8. Quy trình thông báo và đánh giá**

[Đ2-A1, Đ3-B1] {Khi đơn đặt phòng thay đổi trạng thái, phát sinh yêu cầu đặt cọc, hủy phòng hoặc thay đổi hạng thành viên, hệ thống tạo thông báo tương ứng cho Customer. Thông báo được hiển thị trên website và lưu lại để khách hàng có thể xem sau.}

[Đ3-A3, Đ3-A4] {Sau khi hoàn tất lưu trú, Customer được phép gửi đánh giá về trải nghiệm. Hệ thống kiểm tra lượt lưu trú đã hoàn tất và chưa được đánh giá trước đó. Staff/Admin có thể xem và phản hồi đánh giá theo quyền hạn.}

## **5\. PHÂN TÍCH CÁC CHỨC NĂNG CRUD VÀ SEARCH**

Hệ thống đáp ứng năm nhóm chức năng cơ bản trên các đối tượng dữ liệu:

| Nhóm chức năng | Nội dung thực hiện |
| ----- | ----- |
| **Read – Xem** | [Đ1-B1, Đ1-C1, Đ1-C3, Đ1-D2, Đ1-D3, Đ1-E6, Đ1-B7, Đ1-B8, Đ1-B10, Đ3-A1, Đ3-A4, Đ3-B1] {Xem danh sách và chi tiết tài khoản, loại phòng, phòng, khách hàng, đơn đặt phòng, phiếu thuê, dịch vụ, hóa đơn, thanh toán, thông tin thành viên, lịch đặt phòng và đánh giá.} |
| **Create – Thêm** | [Đ1-A3, Đ1-B1, Đ1-C1, Đ1-C3, Đ1-D3, Đ1-E2, Đ1-E9, Đ1-B7, Đ1-B8, Đ2-B1, Đ3-A3] {Đăng ký tài khoản Customer; Admin tạo tài khoản nội bộ; Admin thêm loại phòng, phòng và dịch vụ; Staff/Admin thêm khách hàng, đơn đặt phòng tại quầy, phiếu thuê và ghi nhận dịch vụ phát sinh; Customer tạo yêu cầu đặt phòng và đánh giá sau lưu trú.} |
| **Update – Cập nhật** | [Đ1-A4, Đ1-A5, Đ1-B1, Đ1-C1, Đ1-C3, Đ1-D2, Đ1-D3, Đ1-E7, Đ1-E8, Đ1-B7, Đ1-B9, Đ1-B10, Đ2-B2, Đ3-B2] {Cập nhật tài khoản cá nhân; Admin cập nhật loại phòng, thông tin phòng và dịch vụ; Staff/Admin cập nhật thông tin khách hàng, trạng thái đơn đặt phòng, tình trạng phòng, phiếu thuê, dịch vụ phát sinh, hóa đơn và thanh toán theo quyền hạn; Admin cập nhật chính sách và chương trình thành viên.} |
| **Delete – Xóa** | [Đ1-B6, Đ1-C2, Đ1-C4] {Admin quản lý việc xóa hoặc khóa tài khoản; xóa loại phòng, phòng, dịch vụ khi chưa phát sinh dữ liệu liên quan. Ưu tiên ngừng hoạt động thay vì xóa dữ liệu đã có giao dịch. Đơn đặt phòng và giao dịch đã phát sinh cần được xử lý bằng trạng thái nghiệp vụ thay vì xóa trực tiếp.} |
| **Search – Tìm kiếm** | [Đ1-B1, Đ1-C1, Đ1-D2, Đ1-D3, Đ1-E6, Đ1-B7, Đ1-B8, Đ1-B10, Đ3-A4, Đ3-B1] {Tìm kiếm tài khoản, loại phòng, phòng, khách hàng, đơn đặt phòng, phiếu thuê, dịch vụ, hóa đơn, thanh toán, thành viên và đánh giá theo các tiêu chí tương ứng.} |

[Đ1-B6, Đ1-C1, Đ1-C4] {Đối với dữ liệu đã phát sinh giao dịch, hệ thống ưu tiên khóa hoặc ngừng hoạt động thay vì xóa trực tiếp nhằm bảo toàn lịch sử và đảm bảo tính toàn vẹn dữ liệu.} Các chức năng Customer chỉ được thao tác trên dữ liệu thuộc tài khoản của mình; Staff thực hiện nghiệp vụ vận hành; Admin có toàn bộ quyền của Staff và quyền quản trị hệ thống.

## **6\. KIỂM SOÁT QUYỀN TRUY CẬP (FILTER)**

[Đ1-A1, Đ1-D1] {Filter được sử dụng để kiểm tra trạng thái đăng nhập và quyền hạn trước khi cho phép truy cập các chức năng. Cụ thể, hệ thống kiểm tra Session, xác định vai trò Guest/Customer/Staff/Admin, ngăn chặn truy cập trái phép và điều hướng người dùng đến trang phù hợp.} Guest chỉ được truy cập chức năng công khai; Customer chỉ được sử dụng chức năng dành cho khách hàng và dữ liệu thuộc tài khoản của mình; Staff được thực hiện nghiệp vụ vận hành; Admin được thực hiện toàn bộ nghiệp vụ của Staff và các chức năng quản trị.

Việc phân quyền cụ thể được áp dụng như sau:

* **Guest:** [Đ1-A1] {Chỉ được truy cập các chức năng công khai như xem thông tin khách sạn, loại phòng, phòng và đăng ký, đăng nhập.}  
* **Customer:** [Đ1-E5] {Được quản lý thông tin cá nhân, đặt phòng, thanh toán, xem thông báo, sử dụng chương trình thành viên và gửi đánh giá. Chỉ được truy cập dữ liệu thuộc tài khoản của mình.}  
* **Staff:** [Đ1-D1] {Được thực hiện các nghiệp vụ vận hành như tra cứu phòng, cập nhật tình trạng phòng, quản lý khách hàng, đặt phòng, nhận phòng, trả phòng, thanh toán, vệ sinh, bảo trì, ghi nhận dịch vụ và xử lý đánh giá. Không được CRUD thông tin cơ bản của phòng và loại phòng.}  
* **Admin:** [Đ1-B1, Đ1-C1, Đ1-C3, Đ1-B7, Đ3-B2, Đ3-B3] {Có toàn bộ quyền của Staff, đồng thời được CRUD phòng, loại phòng, dịch vụ, quản lý tài khoản, thiết lập chính sách, quản lý chương trình thành viên và xem báo cáo thống kê.}

[Đ1-E5] {Lưu ý: Việc phân quyền không chỉ thực hiện bằng cách ẩn các chức năng trên giao diện JSP mà còn phải kiểm tra tại các Servlet xử lý nghiệp vụ. Đặc biệt, cần kiểm tra quyền sở hữu dữ liệu đối với Customer, tránh trường hợp người dùng thay đổi ID trên URL để xem hoặc chỉnh sửa đơn đặt phòng, hóa đơn và thông tin của khách hàng khác.}

## **7\. GHI CHÚ CÁC NỘI DUNG ĐÃ CHỈNH SỬA VÀ BỔ SUNG**

| Vị trí trong tài liệu | Nội dung chỉnh sửa/bổ sung |
| ----- | ----- |
| **1.1, 1.2, 1.3** | Bổ sung phạm vi quản lý đặt cọc, hủy phòng, vệ sinh – bảo trì, dịch vụ phát sinh, thông báo, lịch đặt phòng, đề xuất phòng, nâng cấp phòng và đánh giá. |
| **2.2 – Customer** | Bổ sung quyền xem dịch vụ phát sinh, nhận thông báo, theo dõi tiền cọc và gửi đánh giá sau lưu trú. |
| **2.3 – Staff** | Thống nhất Staff chỉ được xem, tìm kiếm và cập nhật tình trạng vận hành phòng; không được CRUD thông tin cơ bản của phòng và loại phòng. Bổ sung nghiệp vụ đặt cọc, hủy phòng, vệ sinh, bảo trì, dịch vụ, nâng cấp phòng, lịch đặt phòng và phản hồi đánh giá. |
| **2.4 – Admin** | Bổ sung quyền quản lý chính sách đặt cọc, hủy phòng, dịch vụ, thông báo, đánh giá và theo dõi vệ sinh – bảo trì. |
| **3.3 – Quản lý loại phòng** | Sửa quyền CRUD loại phòng: chỉ Admin được thêm, sửa, xóa; Staff chỉ được xem và tìm kiếm. |
| **3.4 – Quản lý phòng** | Sửa quyền CRUD phòng: chỉ Admin được thêm, sửa, xóa thông tin cơ bản; Staff chỉ được xem, tìm kiếm và cập nhật trạng thái vận hành. Làm rõ trạng thái Available, Occupied, Cleaning và Maintenance. |
| **3.6 – Quản lý đặt phòng** | Làm rõ Customer đặt theo loại phòng và số lượng phòng, Staff phân công phòng thực tế. Bổ sung thời hạn giữ Pending 15 phút, kiểm tra khả năng đáp ứng khi tạo và xác nhận đơn, xử lý giao dịch đồng thời để tránh đặt trùng. Bổ sung tiền cọc 20%, thời hạn thanh toán, chính sách hủy, hoàn tiền và NoShow. Bổ sung trạng thái Expired. |
| **3.7 – Quản lý thuê phòng và nhận phòng** | Bổ sung phân công phòng thực tế và nghiệp vụ nâng cấp phòng, tính chênh lệch giá, lưu lịch sử đổi phòng. |
| **3.8 – Quản lý trả phòng và thanh toán** | Tách trạng thái lưu trú khỏi trạng thái thanh toán; không bắt buộc thanh toán đủ mới được xác nhận trả phòng. Bổ sung quản lý tiền cọc, dịch vụ phát sinh, vệ sinh và bảo trì phòng. |
| **3.9 – Chương trình khách hàng thân thiết** | Làm rõ thời điểm xét hạng: hạng đạt được trong năm hiện tại có hiệu lực trong năm tiếp theo và được đánh giá lại cuối năm. Làm rõ cách tính điểm dựa trên chi tiêu thực tế đủ điều kiện. |
| **3.10 – 3.14** | Bổ sung các nghiệp vụ thông báo, lịch đặt phòng Calendar, đề xuất phòng phù hợp, đánh giá – phản hồi; cập nhật mục tìm kiếm để bao gồm dịch vụ, hóa đơn, thanh toán và đánh giá. |
| **4.2 – 4.8** | Cập nhật quy trình tổng thể để đồng bộ với các nghiệp vụ mới: đặt cọc, hủy phòng, NoShow, dịch vụ phát sinh, vệ sinh – bảo trì, thông báo và đánh giá. |
| **5 – CRUD và Search** | Điều chỉnh quyền thêm, sửa, xóa phòng và loại phòng; bổ sung các đối tượng dịch vụ, đánh giá, thanh toán và thông báo vào phạm vi chức năng. |
| **6 – Filter** | Làm rõ quyền truy cập theo bốn vai trò, đặc biệt là giới hạn quyền CRUD phòng và loại phòng của Staff; bổ sung kiểm tra quyền đối với các nghiệp vụ mới. |

**Các nghiệp vụ được bổ sung theo đúng phạm vi đã chọn:**

* **A1:** Quản lý đặt cọc, chính sách hủy phòng, hoàn tiền và NoShow.  
* **A2:** Quản lý vệ sinh và bảo trì phòng.  
* **A3:** Quản lý dịch vụ phát sinh trong thời gian lưu trú.  
* **A4:** Thông báo trạng thái đơn đặt phòng và các thông tin liên quan.  
* **B5:** Quản lý lịch đặt phòng dạng Calendar.  
* **B6:** Đề xuất phòng phù hợp theo nhu cầu và ngân sách.  
* **B7:** Nâng cấp phòng (Room Upgrade).  
* **B9:** Đánh giá và phản hồi sau lưu trú.

**Không bổ sung B8 – Voucher/Promo Code** theo yêu cầu để tránh làm phạm vi nghiệp vụ quá phức tạp.

