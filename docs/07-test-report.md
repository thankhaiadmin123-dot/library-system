# TEST REPORT – HỆ THỐNG QUẢN LÝ THƯ VIỆN TRỰC TUYẾN

| Thông tin | Nội dung |
|---|---|
| Đề tài | Kiểm thử phần mềm hệ thống quản lý thư viện trực tuyến |
| Sinh viên | Thân Duy Khải – DTC235200391 – CNTT K22G |
| Giảng viên hướng dẫn | TS. Vũ Huy Lượng |
| Ngày tổng hợp | 14/12/2026 (UTC+7) |
| Phiên bản báo cáo | 1.1 – Báo cáo kỹ thuật cập nhật sau PR #13, trước nghiệm thu |
| Mã nguồn | [library-system](https://github.com/thankhaiadmin123-dot/library-system) |
| Mốc kiểm thử cuối (revision Sonar xác nhận; CI artifacts do sinh viên gửi theo mốc này) | [64a9770](https://github.com/thankhaiadmin123-dot/library-system/commit/64a9770), nhánh main |
| Trạng thái nghiệm thu | Chưa có xác nhận của giảng viên |

## 1. Mục tiêu, phạm vi và môi trường

Báo cáo tổng hợp kết quả thực thi của Unit Test, API Test, UI Test, kiểm thử hiệu năng, bảo mật cơ bản, phân tích mã tĩnh và quản lý lỗi; đối chiếu tiêu chí tại Test Plan mục 7. Các nghiệp vụ ưu tiên: đăng nhập/phân quyền, tìm kiếm sách, mượn/trả sách và quản trị người dùng/sách. Số liệu test là lượt thực thi theo bộ test, không phải 177 yêu cầu hoặc 177 test case nghiệp vụ khác nhau.

- Unit/API: Java 17, Maven, JUnit 5, Mockito, RestAssured; API integration dùng H2 ở chế độ tương thích MySQL theo thiết kế test.
- UI, JMeter và ZAP: ứng dụng Docker Compose với Spring Boot, React/nginx, MySQL; UI dùng Playwright Chromium trên CI, lần chạy lại local dùng Microsoft Edge.
- CI: GitHub Actions; SonarQube Community Build chạy trên instance tạm thời, tách backend và frontend; các tiêu chí Quality Gate riêng.
- Ngoài phạm vi: thanh toán, tích hợp bên thứ ba, gia hạn/đặt trước, RFID, thiết bị di động thật, tải lớn hơn 200 người dùng, thẩm định an toàn production toàn diện. Acceptance Testing cần demo với đầu vào mới của giảng viên.

## 2. Tóm tắt kết quả kiểm thử tự động

Nguồn cuối (tên ZIP người dùng tải lên; bản sao chuẩn hóa nằm trong docs/reports/final/64a9770/): backend-reports(1).zip (Surefire và Failsafe), ui-and-zap-reports(1).zip (JUnit XML của Playwright), xuất ngày 14/12/2026 theo giờ Việt Nam.

| Mức kiểm thử | Tổng | Pass | Fail | Error | Skip | Tỷ lệ pass |
|---|---:|---:|---:|---:|---:|---:|
| Unit | 61 | 61 | 0 | 0 | 0 | 100% |
| API | 97 | 97 | 0 | 0 | 0 | 100% |
| UI | 19 | 19 | 0 | 0 | 0 | 100% |
| Tổng | 177 | 177 | 0 | 0 | 0 | 100% |

Tỷ lệ pass = số test pass / tổng số test × 100%. Tất cả test trong ba bộ kết quả cuối đều đã thực thi, không bỏ qua.

### 2.1 Unit Test

| Lớp | Pass/Tổng |
|---|---:|
| JwtServiceTest | 5/5 |
| AuthServiceTest | 7/7 |
| BookManagementServiceTest | 6/6 |
| BookServiceTest | 9/9 |
| CoverServiceTest | 5/5 |
| LoanQueryServiceTest | 8/8 |
| LoanServiceTest | 16/16 |
| UserServiceTest | 5/5 |

### 2.2 API Test

| Lớp | Pass/Tổng |
|---|---:|
| AuthApiIT | 11/11 |
| BookApiIT | 15/15 |
| CoverApiIT | 5/5 |
| ErrorHandlingApiIT | 7/7 |
| LoanApiIT | 15/15 |
| ManagementApiIT | 9/9 |
| SecurityApiIT | 8/8 |
| TraceabilityApiIT | 5/5 |
| UserApiIT | 8/8 |
| ValidationMessageApiIT | 14/14 |

So với bộ lịch sử, bổ sung 2 kiểm thử hồi quy (multipart không hợp lệ và request có cookie token nhưng không có Authorization header), sau đó bổ sung 5 kiểm thử tại PR #13: quyền mặc định khi gửi role ADMIN lúc đăng ký, thông báo lỗi xác thực nhất quán, header trên phản hồi chứa XSS payload, tồn kho sau trả hai lần và cấu trúc lỗi 400/404/409. TraceabilityApiIT 5/5 PASS tại CI mới nhất.

### 2.3 UI Test

| Suite | Pass/Tổng |
|---|---:|
| auth.spec.js | 6/6 |
| loan.spec.js | 6/6 |
| management.spec.js | 7/7 |

Thời gian Playwright CI theo JUnit XML: 13,704 giây. Lần local ban đầu 19 failed vì thiếu Chromium executable, không phải 19 lỗi nghiệp vụ; chạy lại local 19/19 pass (13,5 giây), chạy CI cuối 19/19 pass. Sự cố môi trường được lưu riêng; tỷ lệ 100% ở bảng tổng hợp chỉ tính bộ kết quả cuối.

## 3. Độ bao phủ mã nguồn (JaCoCo)

Nguồn: backend-reports(1).zip, site/jacoco/jacoco.xml.

| Chỉ số | Covered | Missed | Tổng | Coverage |
|---|---:|---:|---:|---:|
| Line | 337 | 23 | 360 | 93,61% |
| Instruction | 2550 | 222 | 2772 | 91,99% |
| Branch | 102 | 56 | 158 | 64,56% |
| Method | 114 | 7 | 121 | 94,21% |
| Class | 30 | 0 | 30 | 100% |
| Complexity (JaCoCo) | 166 | 44 | 210 | 79,05% |

### 3.1 Lớp ưu tiên theo cấu hình Maven

| Lớp | Line covered/Tổng | Line coverage | Ngưỡng | Kết quả |
|---|---:|---:|---:|---|
| AuthService | 17/19 | 89,47% | 70% | Đạt |
| LoanService | 51/51 | 100% | 70% | Đạt |
| UserService | 15/15 | 100% | 70% | Đạt |
| JwtService | 13/13 | 100% | 70% | Đạt |
| JwtAuthFilter | 17/17 | 100% | 70% | Đạt |
| Toàn bundle đo bởi JaCoCo | 337/360 | 93,61% | 60% | Đạt |

Package security: 65/65 dòng (100%), 3/4 nhánh (75%). Package service: 153/161 dòng (95,03%). LoanService: 20/20 nhánh. Không suy luận line coverage 100% đồng nghĩa phủ toàn bộ nhánh hoặc toàn bộ hành vi.

### 3.2 Phân tích phần chưa phủ

56 nhánh và 23 dòng chưa được phủ. Theo XML, DataInitializer có 11 nhánh chưa phủ, GlobalExceptionHandler 3, JwtAuthFilter 1; CoverService có nhiều nhánh chưa phủ (các dòng 28, 40, 79–83). AuthService chưa phủ dòng 37–38, BookService dòng 41. Các lớp có nhánh xử lý dữ liệu lỗi, ngoại lệ, điều kiện biên và khởi tạo cần bổ sung test đầu vào tương ứng. Cần đối chiếu số dòng với phiên bản source được phân tích trước khi xác định chính xác từng điều kiện. Chưa có căn cứ coi các nhánh này là bất khả đạt; không loại chúng khỏi chỉ số để làm tăng coverage.

## 4. Kiểm thử hiệu năng (JMeter)

Nguồn: summary.csv của Nightly performance #1, chạy thủ công trên main trước commit tổng kết tài liệu. JMeter 5.6.3; 4 mức tải 10/50/100/200, ramp-up 60 giây, 30 vòng, ba giao dịch tìm kiếm/đặt mượn/trả sách. Số người dùng đạt đỉnh bằng mức cấu hình ở cả bốn lần.

| User | Giao dịch | Samples | Avg (ms) | P95 (ms) | P99 (ms) | Throughput (giao dịch/s) | Error | Kết quả |
|---:|---|---:|---:|---:|---:|---:|---:|---|
| 10 | Tìm kiếm | 300 | 7.39 | 12 | 16 | 2.09 | 0.0% | PASS |
| 10 | Đặt mượn | 300 | 12.92 | 20 | 33 | 2.09 | 0.0% | PASS |
| 10 | Trả sách | 300 | 11.17 | 17 | 20 | 2.09 | 0.0% | PASS |
| 50 | Tìm kiếm | 1500 | 3.5 | 5 | 6 | 10.13 | 0.0% | PASS |
| 50 | Đặt mượn | 1500 | 7.28 | 10 | 12 | 10.13 | 0.0% | PASS |
| 50 | Trả sách | 1500 | 6.37 | 8 | 10 | 10.13 | 0.0% | PASS |
| 100 | Tìm kiếm | 3000 | 2.83 | 4 | 5 | 20.19 | 0.0% | PASS |
| 100 | Đặt mượn | 3000 | 6.02 | 8 | 10 | 20.19 | 0.0% | PASS |
| 100 | Trả sách | 3000 | 5.53 | 8 | 9 | 20.19 | 0.0% | PASS |
| 200 | Tìm kiếm | 6000 | 2.73 | 4 | 6 | 40.3 | 0.0% | PASS |
| 200 | Đặt mượn | 6000 | 5.93 | 8 | 11 | 40.3 | 0.0% | PASS |
| 200 | Trả sách | 6000 | 5.58 | 8 | 10 | 40.3 | 0.0% | PASS |

| Mức tải | Tổng samples nghiệp vụ | P95 lớn nhất trong ba luồng | Tổng throughput xấp xỉ | Tỷ lệ lỗi |
|---:|---:|---:|---:|---:|
| 10 | 900 | 20 ms | 6,27/s | 0% |
| 50 | 4.500 | 10 ms | 30,39/s | 0% |
| 100 | 9.000 | 8 ms | 60,57/s | 0% |
| 200 | 18.000 | 8 ms | 120,90/s | 0% |
| Tổng | 32.400 | Không gộp percentile các lần chạy | — | 0% |

Tại 100 user, P95 của từng luồng tối đa 8 ms, nhỏ hơn 2.000 ms; tỷ lệ lỗi 0%, thấp hơn 1%. Mức 100 đạt tiêu chí đề cương. Cả 12 dòng summary đều PASS, số mẫu khớp dự kiến. Throughput tổng là tổng ba throughput đã làm tròn có cùng khoảng đo; không phải tốc độ tối đa production. Không gộp 32.400 mẫu nghiệp vụ vào 177 test tự động ở mục 2.

P95 không tăng khi tải tăng trong các lượt chạy này; chưa quan sát được dấu hiệu nghẽn theo latency/error ở phạm vi tải đo. Không có telemetry CPU/RAM/DB/IO và không có phép thử trên 200 user nên không xác định được điểm bão hòa hoặc nguyên nhân giảm latency. Cần đo tải kéo dài, dữ liệu thực và các tài nguyên trước khi suy rộng. Lưu raw JTL, HTML report, log và summary.csv trong artifact jmeter-results. Lượt manual thành công 12 phút 20 giây; lịch nightly đã cấu hình, chưa có bằng chứng lượt tự kích hoạt theo lịch.

## 5. Kiểm thử bảo mật cơ bản (OWASP ZAP và API Security)

Nguồn: ui-and-zap-reports(1).zip/security/zap/out/{baseline,api-auth}.json và log; exit-codes.txt.

| Mức rủi ro ZAP (theo nhóm alert JSON) | Baseline | Authenticated API |
|---|---:|---:|
| High | 0 | 0 |
| Medium | 0 | 0 |
| Low | 0 | 0 |
| Informational | 2 | 3 |
| Tổng nhóm | 2 | 3 |

- Baseline: Modern Web Application (2 instances), Storable and Cacheable Content (5 instances). Exit code 2, log ghi 2 WARN, 0 FAIL; không gọi là quét sạch tuyệt đối.
- API: A Client Error response code was returned by the server (72 instances), Authentication Request Identified (1), Non-Storable Content (5). Exit code 0. Các nhóm thông tin không phải lỗ hổng đã xác nhận. Instance không đồng nghĩa với số lỗ hổng.
- SecurityApiIT 8/8 pass; kiểm thử các trường hợp SQL injection ở login, JWT bị sửa, token chỉ qua cookie thiếu Authorization, security headers, dữ liệu XSS được lưu dưới dạng dữ liệu, phân quyền, tài khoản bị khóa và không lộ password trong API me. Các bài test phân quyền/IDOR còn nằm trong bộ API nghiệp vụ. Kết quả chỉ chứng minh các trường hợp đã thực thi.
- Issue #3: lỗi xử lý multipart được ghi nhận từ log và bổ sung kiểm thử hồi quy trả 400; ErrorHandlingApiIT cuối 7/7 pass. Issue #8: đánh giá cảnh báo CSRF, ghi nhận ngoại lệ quy tắc Sonar có giải trình và test hồi quy; không coi là lỗ hổng CSRF đã xác nhận hay bằng chứng không có mọi rủi ro CSRF.
- Nhật ký/báo cáo ZAP trước sửa lưu ở docs/reports/security trên máy thực hiện; bộ ZIP cung cấp cho lần tổng hợp này chứa kết quả cuối. Chưa đối chiếu lại số cảnh báo trước sửa từ JSON gốc trong lần lập báo cáo này, không tự điền số liệu trước sửa.
- Issue #9: npm audit từng báo 4 high và 1 moderate. Chưa đánh giá lại từng dependency, không khẳng định đã vá hoặc khai thác được. Cần xử lý/rà soát trước triển khai production; không cộng các advisory này vào số lỗ hổng ZAP.

## 6. Phân tích chất lượng mã tĩnh (SonarQube)

Nguồn: sonar-ci-reports(1).zip/sonar-ci-reports/{backend,frontend}-{metrics,quality-gate,gate-definition}.json và scan.log, revision 64a9770 được log xác nhận.

| Chỉ số | Backend | Frontend |
|---|---:|---:|
| SonarQube Coverage | 84,7% | 0,0% (chưa có LCOV) |
| Duplication | 0,0% | 0,0% |
| Tổng issues (violations) | 0 | 0 |
| Security Rating | A | A |
| Reliability Rating | A | A |
| Maintainability Rating | A | A |
| Cognitive Complexity | 56 | 104 |
| NCLOC | 1.288 | 4.284 |
| Quality Gate theo gate riêng | Passed | Passed |

MQR lưu tổng violations và rating; báo cáo metrics này không tách riêng số bugs/vulnerabilities/code smells theo Standard Experience, không suy diễn các số phân loại riêng ngoài dữ liệu. Coverage JaCoCo là line coverage của các lớp đo được; coverage Sonar là chỉ số riêng, không lấy Sonar 84,7% thay JaCoCo 93,61%.

- Backend: gate định nghĩa coverage tổng ≥60%, duplication ≤3%, 3 rating A; new-code issues =0, security hotspots reviewed 100%, duplicate ≤3% và coverage ≥80%. Trạng thái cuối OK; JSON projectStatus thực tế đánh giá 5 điều kiện overall.
- Frontend: gate định nghĩa new-code issues =0, hotspots reviewed 100%, duplicate ≤3%, ratings A; overall duplicate ≤3%, ratings A. Không đặt coverage do chưa tích hợp LCOV; gate custom báo caycStatus non-compliant so với khuyến nghị tích hợp, nhưng projectStatus OK. JSON cuối đánh giá 4 điều kiện overall.
- Instance CI tạm thời chưa xác lập baseline new-code bền vững, nên không ghi nhận các điều kiện new-code là đã được chứng minh chỉ từ gate tổng. Sonar chạy main, không phải required check trên PR theo cấu hình hiện hành.
- So sánh: báo cáo nhóm #7 ghi nhận 8 vấn đề frontend ban đầu, 0 ở lần phân tích cuối. Backend JSON trước xử lý có Security Rating D (4), 1 issue; cuối A (1), 0 issues. Đây là thay đổi chất lượng ghi nhận theo chính sách phân tích và ngoại lệ được giải trình; không tương đương xác nhận đã loại bỏ một lỗ hổng thực tế.

## 7. Quản lý lỗi và mật độ lỗi

Nguồn: docs/defects/defects.csv, github-issues.json, kết quả tools/defect_density.py tại mốc quản lý lỗi 2c56e5f. Chưa có bản xuất Issues mới hơn; PR #13 bổ sung test và ảnh, không sửa mã production.

| Issue | Nội dung | Phân loại | Priority | Trạng thái | Truy vết |
|---|---|---|---|---|---|
| [#3](https://github.com/thankhaiadmin123-dot/library-system/issues/3) | Multipart API | Lỗi chức năng S3 | P1 | Closed | 91bdba2 (*) |
| [#4](https://github.com/thankhaiadmin123-dot/library-system/issues/4) | Dependency Playwright | Hạ tầng CI S2 | P1 | Closed | 9afacf7 |
| [#5](https://github.com/thankhaiadmin123-dot/library-system/issues/5) | Quyền thực thi ZAP | Hạ tầng CI S2 | P1 | Closed | 9afacf7 |
| [#6](https://github.com/thankhaiadmin123-dot/library-system/issues/6) | Chính sách mật khẩu Sonar | Hạ tầng CI S2 | P1 | Closed | b308029 |
| [#7](https://github.com/thankhaiadmin123-dot/library-system/issues/7) | 8 phát hiện frontend | Phân tích tĩnh S3 | P2 | Closed | 91bdba2 (*) |
| [#8](https://github.com/thankhaiadmin123-dot/library-system/issues/8) | CSRF | Rà soát, giải trình | P1 | Closed | 281b8d7 |
| [#9](https://github.com/thankhaiadmin123-dot/library-system/issues/9) | npm audit | Cảnh báo chưa xác minh | P1 | Open | Chưa có |

7 Issue, 6 closed, 1 open; tỷ lệ đóng Issue 85,71% không phải tỷ lệ sửa lỗi chức năng. Issue lập hồi cứu không đại diện thời gian phát hiện/sửa thực tế. (*) 91bdba2 là snapshot sau sửa trước khi có Git, không phải commit sửa riêng.

Defect density = lỗi chức năng đã xác nhận / (LOC/1000). LOC ước lượng theo dòng mã vật lý của các lớp production ánh xạ, không phải NCLOC Sonar.

| Module | LOC | Lỗi chức năng ghi nhận (cả open và closed) | Lỗi/KLOC |
|---|---:|---:|---:|
| auth | 210 | 0 | 0,00 |
| book | 239 | 1 | 4,18 |
| loan | 150 | 0 | 0,00 |
| user | 83 | 0 | 0,00 |
| Tổng phạm vi ánh xạ | 682 | 1 | 1,47 |

Không tính hạ tầng CI/CD, nhóm phát hiện Sonar, rà soát CSRF hay advisory chưa kiểm chứng. Không tính mã shared, DTO, config, exception ngoài danh sách lớp chỉ định, frontend và test vào mẫu số. Lỗi #3 gán book theo nghiệp vụ ảnh bìa bị ảnh hưởng. Số 0 là chưa ghi nhận lỗi trong dữ liệu này, không chứng minh không có lỗi. Tổng 682 LOC không đại diện toàn backend.

## 8. CI/CD và minh chứng chạy lại

- CI workflow chạy push và pull_request: build, Unit/API/JaCoCo, UI và ZAP; báo cáo trong backend-reports, ui-and-zap-reports.
- SonarQube Quality Gates chạy main; artifact sonar-ci-reports. Log ở mốc 64a9770 báo PASSED cho hai project.
- Nightly performance có manual dispatch và cron; manual run thành công, chưa xác nhận scheduled run thực tế.
- PR #1 xác minh kịch bản checks xanh trước khi merge; PR #2 tích hợp nightly, PR #10 tích hợp quản lý lỗi, PR #11 báo cáo, PR #12 RTM, PR #13 kiểm thử API bổ sung và ảnh responsive. Đã có minh chứng kịch bản merge thành công. Chưa xác minh riêng saved ruleset Active hoặc kịch bản check đỏ bị chặn, không tuyên bố đã kiểm chứng đầy đủ khả năng chặn merge.
- [CI và lịch sử chạy](https://github.com/thankhaiadmin123-dot/library-system/actions)
- [PR #1](https://github.com/thankhaiadmin123-dot/library-system/pull/1), [PR #2](https://github.com/thankhaiadmin123-dot/library-system/pull/2), [PR #10](https://github.com/thankhaiadmin123-dot/library-system/pull/10), [PR #13](https://github.com/thankhaiadmin123-dot/library-system/pull/13).
- [CI #2 – lần sửa Playwright/ZAP thành công](https://github.com/thankhaiadmin123-dot/library-system/actions/runs/49094356607)
- Cần giữ link run cuối cụ thể cho CI/Sonar/nightly cùng file ZIP. Báo cáo không tự tạo run ID chưa được đối chiếu.

## 9. Các mốc đánh giá và diễn biến

| Chỉ số | 13/12/2026 (W50, local) | 14/12/2026 (W51, CI 2c56e5f) | 14/12/2026 (W51, CI 64a9770) |
|---|---:|---:|---:|
| Unit test pass | 61 | 61 | 61 |
| API test pass | 90 | 92 | 97 |
| UI test pass (lượt chạy lại) | 19 | 19 | 19 |
| Tổng test pass | 170 | 172 | 177 |
| Pass rate của bộ kết quả được chọn | 100% | 100% | 100% |
| JaCoCo Line Coverage | 93,49% (316/338) | 93,61% (337/360) | 93,61% (337/360) |
| Branch Coverage | 64,56% | 64,56% | 64,56% |
| Lỗi chức năng đang mở | Chưa có dữ liệu | 0 đã ghi nhận | 0 theo danh sách lỗi hiện có |

Ba snapshot thuộc hai tuần ISO liên tiếp và chỉ cách nhau khoảng một ngày theo UTC+7; mốc local gồm các lượt riêng cùng ngày. Không gọi đây là xu hướng 10 tuần. API tăng 7 kiểm thử so với local, trong đó 5 kiểm thử mới không tăng line/branch coverage so với CI 2c56e5f vì tập trung assertion và hành vi đã được thực thi. W51 trong weekly-metrics.csv lấy snapshot cuối 177 pass; test-milestones.csv giữ cả mốc 172 để truy vết, không cộng dồn hai lượt CI. Không gán 0 cho dữ liệu chưa có.

![Hai mốc đánh giá chất lượng](reports/trend.png)

![Lịch sử UI Test](reports/ui-run-history.png)

Nguồn: historical-test-reports.zip, các ZIP CI cuối, reports/weekly-metrics.csv và reports/test-milestones.csv; script tools/weekly_trend.py tạo lại ảnh.

### 9.1. Kết quả Test Case thiết kế và ma trận RTM

82 test case thiết kế, 81 PASS (98,78%), 0 FAIL, 1 Chưa xác minh (TC-COMP-001). 11/11 FR có test case thiết kế và ít nhất một test case PASS. 4/4 NFR có test case thiết kế. Không đồng nhất 82 test case với 177 lượt kiểm thử tự động.

TC-COMP-002 PASS theo kiểm tra thủ công của sinh viên tại 360×800, 768×1024 và 1920×1080; 4 ảnh Mobile được lưu tại docs/compatibility/responsive, Tablet/Desktop dựa trên xác nhận không lỗi, không có ảnh riêng. TC-COMP-001 chưa có bộ kết quả đầy đủ Chrome/Firefox/Edge; Chromium CI và Edge local đã có minh chứng riêng. Xem [biên bản tương thích](compatibility/verification.md). Đây không phải xác nhận tương thích mọi thiết bị hoặc trình duyệt.

## 10. Đối chiếu tiêu chí phát hành và kiến nghị

| Tiêu chí Test Plan mục 7 | Thực tế | Đánh giá |
|---|---|---|
| 100% test tự động pass | 177/177 | Đạt |
| Backend line coverage ≥60% | 93,61% | Đạt |
| Lớp ưu tiên line coverage ≥70% | 89,47–100% | Đạt |
| Quality Gate đạt | Cả backend/frontend OK với gate riêng | Đạt trong phạm vi gate |
| 100 user P95 ≤2.000 ms | P95 cao nhất 8 ms | Đạt |
| 100 user error ≤1% | 0% | Đạt |
| Không phát hiện High còn mở theo ZAP | 0 nhóm High cuối | Đạt trong phạm vi quét |
| Không lỗi S1/S2 đã xác nhận còn mở | 0 theo danh sách đã ghi nhận | Đạt theo dữ liệu hiện có |
| Test case thiết kế có minh chứng đầy đủ | 81/82 (98,78%) | Còn TC-COMP-001 chưa xác minh đầy đủ |
| Acceptance Testing | Chưa có biên bản nghiệm thu | Chờ đánh giá |

**Khuyến nghị: SẴN SÀNG CÓ ĐIỀU KIỆN cho trình diễn/đề xuất nghiệm thu, chưa phê duyệt production.** Kết quả kỹ thuật cuối đáp ứng các điều kiện đo được của Test Plan trong phạm vi đã thực thi. Còn 1 TC tương thích đa trình duyệt chưa đủ minh chứng. Trước triển khai thực tế cần:

1. P1: kiểm tra lại npm audit, xác định phạm vi ảnh hưởng, cập nhật tương thích, chạy lại build/test/scan và xử lý Issue #9.
2. P1: nghiệm thu với dữ liệu mới, kiểm tra cấu hình triển khai (tài khoản mặc định, secret, HTTPS, backup/restore, quyền CSDL); xác minh biện pháp bảo mật phù hợp môi trường thật.
3. P2: bổ sung kiểm thử nhánh, đặc biệt CoverService, DataInitializer, exception handling; đánh giá coverage frontend bằng LCOV và bổ sung quality gate khi phù hợp.
4. P2: thử tải dài hơn với telemetry máy/DB và dữ liệu gần thực tế; theo dõi cron CI, baseline Sonar bền vững và chứng minh quy tắc chặn merge khi check đỏ.
5. Lưu các log trước/sau ZAP và đường dẫn run cụ thể; xác minh dữ liệu báo cáo khớp commit nộp. Không dùng kết quả trên để cam kết an toàn hoặc khả năng chịu tải vô hạn.

## 11. Danh mục minh chứng cần nộp/kiểm tra

| Minh chứng | Vị trí dự kiến trong thư mục nộp |
|---|---|
| Test Plan, Scenario, Test Case, RTM | docs/03-test-plan.md, docs/04-test-scenarios.md, docs/test-cases/ |
| Bộ báo cáo CI cuối | docs/reports/final/64a9770/backend-reports.zip; ui-and-zap-reports.zip; sonar-ci-reports.zip |
| Lịch sử local | docs/reports/historical-test-reports.zip; unit-test/; api-test/; jacoco/; ui-test/ |
| JMeter | docs/reports/ci-cd/jmeter-results/ (raw JTL, HTML, summary.csv, log) |
| ZAP trước/sau | docs/reports/security/; final/64a9770/ui-and-zap-reports.zip |
| Sonar | docs/reports/sonar/; final/64a9770/sonar-ci-reports.zip |
| Issues và density | docs/defects/defects.csv; ghi-chu-defect-density.md; docs/reports/defects/github-issues.json; defect-density.md; ảnh Issues |
| Tương thích | docs/compatibility/verification.md và responsive/ |
| Các mốc và biểu đồ | docs/reports/weekly-metrics.csv; test-milestones.csv; ui-run-history.csv; trend.png; ui-run-history.png |
| Bằng chứng GitHub Actions/PR | docs/reports/ci-cd/; link workflow và link run cụ thể |
| Nghiệm thu | Biên bản hoặc xác nhận sau demo (chưa có) |

Các file báo cáo raw nằm ở thư mục minh chứng local, có thể được .gitignore loại khỏi repository. Giữ nguyên bản gốc; riêng các link hình trong báo cáo chỉ hiển thị trên GitHub nếu ảnh cũng được đưa vào Git. Không đưa token, bí mật, thông tin xác thực hoặc dữ liệu nhạy cảm vào repository.

Báo cáo được lập từ bằng chứng do sinh viên cung cấp, với hỗ trợ tổng hợp của ChatGPT; sinh viên cần kiểm tra số liệu, đối chiếu log và tự giải trình khi nghiệm thu. Chưa có chữ ký hoặc xác nhận phê duyệt của giảng viên.
