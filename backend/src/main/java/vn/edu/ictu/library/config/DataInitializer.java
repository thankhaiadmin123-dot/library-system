package vn.edu.ictu.library.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.ictu.library.entity.Book;
import vn.edu.ictu.library.entity.Role;
import vn.edu.ictu.library.entity.User;
import vn.edu.ictu.library.repository.BookRepository;
import vn.edu.ictu.library.repository.UserRepository;

/** Nạp dữ liệu mẫu (idempotent) để demo và để bộ kiểm thử có tài khoản/sách nền. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final BookRepository books;
    private final PasswordEncoder encoder;
    @Value("${app.seed.perf:false}")
    private boolean seedPerf;

    // isbn, tiêu đề, tác giả, thể loại, số bản, mô tả / cốt truyện
private static final String[][] DEFAULT_BOOKS = {
        {"978-0132350884", "Clean Code", "Robert C. Martin", "Lập trình", "5",
            "Cuốn sách dạy cách viết mã sạch: đặt tên rõ nghĩa, hàm ngắn gọn chỉ làm một việc, xử lý lỗi gọn gàng và biết nhận ra mùi mã xấu. Qua nhiều ví dụ cải tiến mã thực tế, tác giả cho thấy mã dễ đọc chính là nền tảng của phần mềm dễ bảo trì."},
        {"978-0201633610", "Design Patterns", "Erich Gamma", "Lập trình", "3",
            "Danh mục 23 mẫu thiết kế hướng đối tượng kinh điển như Singleton, Observer, Factory, Strategy. Mỗi mẫu được trình bày bằng bài toán, lời giải và sự đánh đổi, giúp lập trình viên có chung một ngôn ngữ khi bàn về thiết kế."},
        {"978-0134685991", "Effective Java", "Joshua Bloch", "Lập trình", "4",
            "Tập hợp các lời khuyên thực hành cho lập trình viên Java: khi nào dùng builder, vì sao nên ưu tiên composition, cách dùng generics, lambda và stream đúng chỗ. Mỗi mục ngắn gọn, có lý do rõ ràng và ví dụ minh họa."},
        {"978-0321125217", "Domain-Driven Design", "Eric Evans", "Lập trình", "2",
            "Hướng dẫn xây dựng phần mềm xoay quanh nghiệp vụ: ngôn ngữ chung giữa chuyên gia và lập trình viên, ranh giới ngữ cảnh, aggregate, repository. Phù hợp với hệ thống lớn có nghiệp vụ phức tạp."},
        {"978-0596007126", "Head First Design Patterns", "Eric Freeman", "Lập trình", "4",
            "Cách học mẫu thiết kế bằng hình vẽ, câu đố và tình huống vui. Từ một bài toán cụ thể, người đọc tự khám phá vì sao cần Strategy, Decorator, Observer thay vì học thuộc định nghĩa."},
        {"978-0262033848", "Introduction to Algorithms", "Thomas H. Cormen", "Thuật toán", "3",
            "Giáo trình thuật toán toàn diện: sắp xếp, cấu trúc dữ liệu, đồ thị, quy hoạch động, thuật toán tham lam và phân tích độ phức tạp. Có chứng minh toán học chặt chẽ nên được dùng rộng rãi trong các trường đại học."},
        {"978-0321573513", "Algorithms", "Robert Sedgewick", "Thuật toán", "3",
            "Trình bày các thuật toán nền tảng như tìm kiếm, sắp xếp, đồ thị, xử lý chuỗi bằng mã Java chạy được, kèm hình minh họa trực quan và so sánh hiệu năng bằng thực nghiệm."},
        {"978-0131103627", "The C Programming Language", "Brian Kernighan", "Lập trình", "2",
            "Cuốn sách ngắn gọn do chính những người tạo ra ngôn ngữ C viết. Qua các bài tập nhỏ về con trỏ, mảng, cấu trúc và nhập xuất, người đọc nắm vững ngôn ngữ và tư duy lập trình hệ thống."},
        {"978-0471469124", "The Art of Software Testing", "Glenford Myers", "Kiểm thử", "5",
            "Cuốn sách kinh điển về kiểm thử: mục tiêu của kiểm thử là tìm ra lỗi chứ không phải chứng minh chương trình đúng. Giới thiệu cách thiết kế test case, giá trị biên, kiểm thử mô-đun và rà soát mã."},
        {"978-0321834577", "Software Testing", "Ron Patton", "Kiểm thử", "4",
            "Nhập môn kiểm thử thực hành: quy trình kiểm thử, viết test case, kiểm thử hộp đen và hộp trắng, báo cáo lỗi, kiểm thử tự động. Văn phong dễ đọc, phù hợp người mới vào nghề."},
        {"978-1119042709", "Foundations of Software Testing", "Dorothy Graham", "Kiểm thử", "3",
            "Giáo trình bám sát chương trình chứng chỉ ISTQB: các mức và loại kiểm thử, kỹ thuật thiết kế test, quản lý rủi ro và quản lý lỗi. Phù hợp để ôn thi và làm nền tảng cho đồ án kiểm thử."},
        {"978-0321146533", "Test Driven Development", "Kent Beck", "Kiểm thử", "3",
            "Giới thiệu vòng lặp Đỏ - Xanh - Tái cấu trúc: viết test thất bại trước, làm cho nó qua, rồi dọn dẹp mã. Qua ví dụ về tiền tệ và xUnit, sách cho thấy test có thể dẫn dắt việc thiết kế như thế nào."},
        {"978-0553213119", "Truyện Kiều", "Nguyễn Du", "Văn học", "6",
            "Truyện thơ lục bát kể cuộc đời lênh đênh của Thúy Kiều: tài sắc vẹn toàn nhưng phải bán mình chuộc cha, trải qua mười lăm năm chìm nổi giữa bao oan trái. Tác phẩm là đỉnh cao của văn học trung đại Việt Nam, thấm đẫm tinh thần nhân đạo."},
        {"978-6042085572", "Dế Mèn phiêu lưu ký", "Tô Hoài", "Văn học", "6",
            "Chú Dế Mèn kiêu ngạo vì sức vóc, trót gây ra cái chết của Dế Choắt rồi ân hận. Sau đó Mèn lên đường phiêu lưu, kết bạn, gặp nhiều thử thách và trưởng thành với bài học về tình bạn và lòng dũng cảm."},
        {"978-6041055117", "Số đỏ", "Vũ Trọng Phụng", "Văn học", "4",
            "Tiểu thuyết trào phúng về Xuân Tóc Đỏ, kẻ hạ lưu nhờ may rủi và mưu mẹo mà trở thành đại danh y, nhà cải cách, anh hùng. Qua tiếng cười, tác giả phơi bày sự lố lăng của xã hội thành thị thời Âu hóa."},
        {"978-6045698891", "Tắt đèn", "Ngô Tất Tố", "Văn học", "4",
            "Cuộc sống cùng cực của chị Dậu trong mùa sưu thuế: bán con, bán chó, vẫn không đủ nộp sưu cho người chồng đang ốm. Tác phẩm tố cáo chế độ thuế khóa tàn bạo và ca ngợi sức mạnh phản kháng của người phụ nữ nông thôn."},
        {"978-0156012195", "Hoàng tử bé", "Antoine de Saint-Exupéry", "Văn học", "5",
            "Một phi công rơi giữa sa mạc gặp cậu bé đến từ một tiểu hành tinh nhỏ. Qua hành trình thăm các hành tinh và tình bạn với con cáo, cậu nhận ra điều quan trọng nhất chỉ có thể nhìn thấy bằng trái tim."},
        {"978-0307474278", "Sapiens", "Yuval Noah Harari", "Lịch sử", "4",
            "Lược sử loài người từ thời săn bắt hái lượm đến kỷ nguyên công nghệ, giải thích vai trò của ngôn ngữ, huyền thoại chung, nông nghiệp, tiền tệ và khoa học trong việc định hình xã hội hiện đại."},
        {"978-0060935467", "To Kill a Mockingbird", "Harper Lee", "Văn học", "3",
            "Qua đôi mắt cô bé Scout ở một thị trấn miền Nam nước Mỹ những năm 1930, truyện kể vụ án một người da đen bị vu oan mà luật sư Atticus Finch quyết tâm bào chữa. Tác phẩm bàn về công lý, định kiến và lòng trắc ẩn."},
        {"978-0451524935", "1984", "George Orwell", "Văn học", "3",
            "Trong xã hội toàn trị do Đại Ca giám sát từng ý nghĩ, Winston âm thầm nghi ngờ sự thật do Đảng áp đặt và phải lòng một người phụ nữ. Cuốn tiểu thuyết cảnh báo về giám sát, tuyên truyền và sự thao túng lịch sử."}
    };

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            seedUser("admin", "Admin@123", "Quản trị viên", "admin@library.vn", Role.ADMIN);
            seedUser("librarian", "Lib@12345", "Thủ thư mẫu", "librarian@library.vn", Role.LIBRARIAN);
            seedUser("member1", "Member@123", "Hội viên một", "member1@library.vn", Role.MEMBER);
            seedUser("member2", "Member@123", "Hội viên hai", "member2@library.vn", Role.MEMBER);
        }
        if (books.count() == 0) {
for (String[] b : DEFAULT_BOOKS) {
                seedBook(b[0], b[1], b[2], b[3], Integer.parseInt(b[4]), b[5]);
            }
        }
        // Điền mô tả còn trống cho sách đã có sẵn trong CSDL (không đụng tới mô tả do người dùng nhập)
for (String[] b : DEFAULT_BOOKS) {
            books.findByIsbn(b[0]).ifPresent(bk -> {
                if (bk.getDescription() == null || bk.getDescription().isBlank()) {
                    bk.setDescription(b[5]);
                    books.save(bk);
                }
            });
        }
        if (seedPerf && !users.existsByUsername("perf001")) {
            for (int i = 1; i <= 200; i++) {
                String n = String.format("perf%03d", i);
                seedUser(n, "Perf@12345", "Perf User " + i, n + "@perf.local", Role.MEMBER);
            }
            for (int i = 1; i <= 10; i++) {
                seedBook(String.format("PERF-%03d", i), "Perf Book " + i, "Perf Author", "PERF", 100000, null);
            }
        }
    }

    private void seedUser(String username, String pw, String name, String email, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(pw));
        u.setFullName(name);
        u.setEmail(email);
        u.setRole(role);
        users.save(u);
    }

    private void seedBook(String isbn, String title, String author, String category, int copies, String description) {
        Book b = new Book();
        b.setIsbn(isbn);
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setTotalCopies(copies);
        b.setAvailableCopies(copies);
        b.setDescription(description);
        books.save(b);
    }
}