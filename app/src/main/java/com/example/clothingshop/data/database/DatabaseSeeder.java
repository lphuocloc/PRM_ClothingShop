package com.example.clothingshop.data.database;

import android.content.Context;
import android.util.Log;

import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductImage;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.model.UserType;
import com.example.clothingshop.domain.model.VariantImage;
import com.example.clothingshop.domain.service.AuthService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * DatabaseSeeder - Lớp tạo dữ liệu mẫu cho ClothingShop Database
 *
 * Tính năng:
 * - Tự động kiểm tra database có dữ liệu chưa
 * - Hỗ trợ xóa dữ liệu cũ và tạo mới
 * - Hash password sử dụng AuthService
 * - Tạo dữ liệu có tính liên kết đúng foreign key constraints
 *
 * Cách sử dụng:
 *
 * 1. Seed bình thường (kiểm tra trước, không xóa dữ liệu cũ):
 *    DatabaseSeeder seeder = new DatabaseSeeder(context);
 *    seeder.seedDatabase();
 *
 * 2. Seed với flag xóa dữ liệu cũ:
 *    DatabaseSeeder seeder = new DatabaseSeeder(context);
 *    seeder.seedDatabase(true);
 *
 * Dữ liệu tạo:
 * - 4 vị trí công việc
 * - 5 tài khoản (1 admin, 2 employee, 2 customer) với password đã hash
 * - 1 admin, 2 nhân viên, 2 khách hàng
 * - 4 danh mục, 4 màu sắc, 4 kích thước
 * - 4 sản phẩm với 8 biến thể
 * - 2 đơn hàng với 3 mục đơn hàng
 * - 2 hóa đơn với 3 mục hóa đơn
 *
 * @author ClothingShop Development Team
 */
public class DatabaseSeeder {
    private static final String TAG = "DatabaseSeeder";
    private final ClothingDatabase database;
    private final AuthService authService;
    private final Executor executor;

    // ID tham chiếu để sử dụng cho foreign keys
    private final List<String> identityIds = new ArrayList<>();
    private final List<String> adminIds = new ArrayList<>();
    private final List<String> employeeIds = new ArrayList<>();
    private final List<String> customerIds = new ArrayList<>();
    private final List<String> positionIds = new ArrayList<>();
    private final List<String> categoryIds = new ArrayList<>();
    private final List<String> colorIds = new ArrayList<>();
    private final List<String> sizeIds = new ArrayList<>();
    private final List<String> productIds = new ArrayList<>();
    private final List<String> variantIds = new ArrayList<>();
    private final List<String> orderIds = new ArrayList<>();
    private final List<String> invoiceIds = new ArrayList<>();

    public DatabaseSeeder(Context context) {
        database = DatabaseProvider.getInstance(context);
        authService = new AuthService(context);
        executor = Executors.newSingleThreadExecutor();
    }

    /**
     * Seed database với dữ liệu mẫu, kiểm tra trước khi seed
     */
    public void seedDatabase() {
        seedDatabase(false);
    }

    /**
     * Seed database với option xóa dữ liệu cũ
     * @param clearExistingData true nếu muốn xóa hết dữ liệu cũ trước khi seed
     */
    public void seedDatabase(boolean clearExistingData) {
        executor.execute(() -> {
            try {
                Log.d(TAG, "Kiểm tra database...");

                // Kiểm tra xem database đã có dữ liệu chưa
                if (!clearExistingData && isDatabaseAlreadySeeded()) {
                    Log.d(TAG, "Database đã có dữ liệu, bỏ qua việc seed");
                    return;
                }

                // Xóa dữ liệu cũ nếu được yêu cầu
                if (clearExistingData) {
                    Log.d(TAG, "Xóa hết dữ liệu cũ...");
                    clearAllData();
                }

                Log.d(TAG, "Bắt đầu tạo dữ liệu mẫu...");

                // Thêm dữ liệu mẫu theo thứ tự phụ thuộc
                seedPositions();
                seedIdentities();
                seedAdmins();
                seedEmployees();
                seedCustomers();
                seedCategories();
                seedColors();
                seedSizes();
                seedProducts();
                //seedProductImages();
                seedProductVariants();
                //seedVariantImages();
                seedOrders();
                seedOrderItems();
                seedInvoices();
                seedInvoiceItems();

                Log.d(TAG, "Hoàn thành tạo dữ liệu mẫu!");
            } catch (Exception e) {
                Log.e(TAG, "Lỗi khi tạo dữ liệu mẫu", e);
            }
        });
    }

    /**
     * Kiểm tra xem database đã có dữ liệu chưa
     */
    private boolean isDatabaseAlreadySeeded() {
        try {
            // Kiểm tra một vài bảng chính
            int identityCount = database.identityDao().getAllIdentities().size();
            int categoryCount = database.categoryDao().getAllCategories().size();
            int productCount = database.productDao().getAllProducts().size();

            boolean hasData = identityCount > 0 || categoryCount > 0 || productCount > 0;

            Log.d(TAG, String.format("Database status - Identities: %d, Categories: %d, Products: %d",
                    identityCount, categoryCount, productCount));

            return hasData;
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi kiểm tra database", e);
            return false;
        }
    }

    /**
     * Xóa hết dữ liệu trong database
     */
    private void clearAllData() {
        try {
            Log.d(TAG, "Bắt đầu xóa dữ liệu...");

            // Tạm thời disable foreign key constraints để xóa dữ liệu
            database.getOpenHelper().getWritableDatabase().execSQL("PRAGMA foreign_keys=OFF;");

            // Xóa tất cả dữ liệu từ các bảng
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM InvoiceItems;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Invoices;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM OrderItems;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Orders;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM VariantImages;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM ProductVariants;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM ProductImages;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Products;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Sizes;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Colors;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Categories;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM CustomerProfiles;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM EmployeeProfiles;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM AdminProfiles;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Identities;");
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM Positions;");

            // Reset AUTO_INCREMENT counters (nếu có)
            database.getOpenHelper().getWritableDatabase().execSQL("DELETE FROM sqlite_sequence;");

            // Bật lại foreign key constraints
            database.getOpenHelper().getWritableDatabase().execSQL("PRAGMA foreign_keys=ON;");

            // Clear cache lists
            identityIds.clear();
            adminIds.clear();
            employeeIds.clear();
            customerIds.clear();
            positionIds.clear();
            categoryIds.clear();
            colorIds.clear();
            sizeIds.clear();
            productIds.clear();
            variantIds.clear();
            orderIds.clear();
            invoiceIds.clear();

            Log.d(TAG, "Đã xóa hết dữ liệu cũ");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi xóa dữ liệu", e);
            // Đảm bảo foreign key constraints được bật lại
            try {
                database.getOpenHelper().getWritableDatabase().execSQL("PRAGMA foreign_keys=ON;");
            } catch (Exception ignored) {}
        }
    }

    private void seedPositions() {
        try {
            Position[] positions = {
                    createPosition("Quản lý cửa hàng", "Quản lý toàn bộ hoạt động của cửa hàng"),
                    createPosition("Nhân viên bán hàng", "Phụ trách tư vấn và bán hàng cho khách"),
                    createPosition("Nhân viên kho", "Quản lý hàng hóa và kiểm kê kho"),
                    createPosition("Thu ngân", "Phụ trách thanh toán và xuất hóa đơn")
            };

            for (Position position : positions) {
                database.positionDao().insert(position);
                positionIds.add(position.getId());
            }

            Log.d(TAG, "Đã tạo " + positions.length + " vị trí công việc");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo positions", e);
        }
    }

    private Position createPosition(String name, String description) {
        Position position = new Position();
        position.setId("pos_" + UUID.randomUUID().toString());
        position.setName(name);
        position.setDescription(description);
        return position;
    }

    private void seedIdentities() {
        try {
            // Sử dụng AuthService để hash password
            String[][] identityData = {
                    {"admin@clothingshop.com", "admin", "admin123", UserType.ADMIN.getValue()},
                    {"manager@clothingshop.com", "manager", "manager123", UserType.EMPLOYEE.getValue()},
                    {"employee1@clothingshop.com", "employee1", "emp123", UserType.EMPLOYEE.getValue()},
                    {"customer1@gmail.com", "customer1", "cust123", UserType.CUSTOMER.getValue()},
                    {"customer2@gmail.com", "customer2", "cust123", UserType.CUSTOMER.getValue()}
            };

            for (String[] data : identityData) {
                String email = data[0];
                String username = data[1];
                String rawPassword = data[2];
                UserType userType = UserType.fromValue(data[3]);

                // Hash password using AuthService
                String hashedPassword = authService.hashPassword(rawPassword);
                if (hashedPassword == null) {
                    Log.e(TAG, "Lỗi khi hash password cho " + email);
                    continue;
                }

                Identity identity = createIdentity(email, username, hashedPassword, userType);
                database.identityDao().insert(identity);
                identityIds.add(identity.getId());

                Log.d(TAG, String.format("Đã tạo tài khoản: %s (type: %s)", email, userType.getValue()));
            }

            Log.d(TAG, "Đã tạo " + identityData.length + " tài khoản đăng nhập");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo identities", e);
        }
    }

    private Identity createIdentity(String email, String username, String hashedPassword, UserType userType) {
        Identity identity = new Identity();
        identity.setId("identity_" + UUID.randomUUID().toString());
        identity.setEmail(email);
        identity.setUsername(username);
        identity.setPassword(hashedPassword); // Đã được hash
        identity.setUserType(userType);
        identity.setStatus("Active");
        identity.setCreatedOn(new Date());
        identity.setModifiedOn(new Date());
        identity.setPhoneNumber("0987654321");
        identity.setFailedLoginAttempts(0);
        return identity;
    }

    private void seedAdmins() {
        try {
            if (!identityIds.isEmpty()) {
                Admin admin = createAdmin(identityIds.get(0), "Quản trị", "Viên", "Nam");
                database.adminDao().insert(admin);
                adminIds.add(admin.getId());

                Log.d(TAG, "Đã tạo 1 admin");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo admins", e);
        }
    }

    private Admin createAdmin(String identityId, String firstName, String lastName, String gender) {
        Admin admin = new Admin();
        admin.setId("admin_" + UUID.randomUUID().toString());
        admin.setIdentityId(identityId);
        admin.setFirstName(firstName);
        admin.setLastName(lastName);
        admin.setGender(gender);
        admin.setSuperAdmin(true);
        admin.setStatus("Active");
        admin.setCreatedOn(new Date());
        admin.setModifiedOn(new Date());
        return admin;
    }

    private void seedEmployees() {
        try {
            if (identityIds.size() >= 3 && !positionIds.isEmpty()) {
                Employee[] employees = {
                        createEmployee(identityIds.get(1), "Nguyễn", "Văn Manager", "Nam", positionIds.get(0)),
                        createEmployee(identityIds.get(2), "Trần", "Thị Bán Hàng", "Nữ", positionIds.get(1))
                };

                for (Employee employee : employees) {
                    database.employeeDao().insert(employee);
                    employeeIds.add(employee.getId());
                }

                Log.d(TAG, "Đã tạo " + employees.length + " nhân viên");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo employees", e);
        }
    }

    private Employee createEmployee(String identityId, String firstName, String lastName, String gender, String positionId) {
        Employee employee = new Employee();
        employee.setId("emp_" + UUID.randomUUID().toString());
        employee.setIdentityId(identityId);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setGender(gender);
        employee.setPositionId(positionId);
        employee.setStatus("Active");
        employee.setCreatedOn(new Date());
        employee.setModifiedOn(new Date());
        return employee;
    }

    private void seedCustomers() {
        try {
            if (identityIds.size() >= 5) {
                Customer[] customers = {
                        createCustomer(identityIds.get(3), "Lê", "Văn Khách", "Nam",
                                new Address("123", "Đường Lê Lợi", "Phường Bến Nghé", "Quận 1", "TP.HCM")),
                        createCustomer(identityIds.get(4), "Phạm", "Thị Mua", "Nữ",
                                new Address("456", "Đường Nguyễn Huệ", "Phường Bến Thành", "Quận 1", "TP.HCM"))
                };

                for (Customer customer : customers) {
                    database.customerDao().insert(customer);
                    customerIds.add(customer.getId());
                }

                Log.d(TAG, "Đã tạo " + customers.length + " khách hàng");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo customers", e);
        }
    }

    private Customer createCustomer(String identityId, String firstName, String lastName, String gender, Address address) {
        Customer customer = new Customer();
        customer.setId("cust_" + UUID.randomUUID().toString());
        customer.setIdentityId(identityId);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setGender(gender);
        customer.setAddress(address);
        customer.setStatus(UserStatus.ACTIVE);
        customer.setCreatedOn(new Date());
        customer.setModifiedOn(new Date());
        return customer;
    }

    private void seedCategories() {
        try {
            Category[] categories = {
                    createCategory("Áo thun", "Các loại áo thun nam nữ", "https://img.icons8.com/ios/50/shirt.png"),
                    createCategory("Quần jean", "Quần jean cao cấp", "https://img.icons8.com/external-royyan-wijaya-detailed-outline-royyan-wijaya/96/external-pant-fashion-royyan-wijaya-detailed-outline-royyan-wijaya.png"),
                    createCategory("Váy đầm", "Váy đầm thời trang", "https://img.icons8.com/ios/100/modelled-dress.png"),
                    createCategory("Phụ kiện", "Túi xách, mũ, khăn", "https://img.icons8.com/windows/96/bracelet.png")
            };

            for (Category category : categories) {
                database.categoryDao().insert(category);
                categoryIds.add(category.getId());
            }

            Log.d(TAG, "Đã tạo " + categories.length + " danh mục");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo categories", e);
        }
    }

    private Category createCategory(String name, String description, String imageUrl) {
        Category category = new Category();
        category.setId("cat_" + UUID.randomUUID().toString());
        category.setName(name);
        category.setDescription(description);
        category.setImageUrl(imageUrl);
        category.setCreatedOn(new Date());
        category.setModifiedOn(new Date());
        return category;
    }

    private void seedColors() {
        try {
            Color[] colors = {
                    createColor("BLACK", "#000000"), //0
                    createColor("WHITE", "#FFFFFF"), //1
                    createColor("RED", "#FF0000"),//2
                    createColor("BLUE", "#0066CC"),//3
                    createColor("02 LIGHT GRAY", "#E5DDDA"), //4
                    createColor("07 GRAY", "#4A4B50"), //5
                    createColor("12 PINK", "#EDCFC5"), //6
                    createColor("15 RED", "#965B61"),//7
                    createColor("34 BROWN", "#B19E7E"),//8
                    createColor("41 YELLOW", "#EEE5D3"),//9
                    createColor("10 PINK", "#EFDDD3"),//10
                    createColor("60 LIGHT BLUE", "#E9F3FC"),//11
                    createColor("62 LIGHT BLUE", "#AFC4DF"),//12
                    createColor("64 BLUE", "#7992B4"),//13
                    createColor("69 NAVY", "#2B2E41"),//14
                    createColor("56 OLIVE", "#746745"),//15
                    createColor("59 DARK GREEN", "#274C4F"),//16
                    createColor("61 BLUE", "#C3D9E6"),//17
                    createColor("30 NATURAL", "#F2EFE6"),//18
                    createColor("63 BLUE", "#B8CDEB"),//19
                    createColor("06 GRAY", "#838384"),//20
                    createColor("05 GRAY", "#94949E"),//21
                    createColor("OGRANGE", "#DD9957"),//22
                    createColor("57 OLIVE", "#535240"),//23
                    createColor("SILVER", "#C4C4C4"),//24
            };

            for (Color color : colors) {
                database.colorDao().insert(color);
                colorIds.add(color.getId());
            }

            Log.d(TAG, "Đã tạo " + colors.length + " màu sắc");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo colors", e);
        }
    }

    private Color createColor(String name, String code) {
        Color color = new Color();
        color.setId("color_" + UUID.randomUUID().toString());
        color.setName(name);
        color.setCode(code);
        color.setCreatedOn(new Date());
        color.setModifiedOn(new Date());
        return color;
    }

    private void seedSizes() {
        try {
            Size[] sizes = {
                    createSize("XS"), //0
                    createSize("S"),//1
                    createSize("M"),//2
                    createSize("L"),//3
                    createSize("XL"),//4
                    createSize("XXL")//5
            };

            for (Size size : sizes) {
                database.sizeDao().insert(size);
                sizeIds.add(size.getId());
            }

            Log.d(TAG, "Đã tạo " + sizes.length + " kích thước");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo sizes", e);
        }
    }

    private Size createSize(String name) {
        Size size = new Size();
        size.setId("size_" + UUID.randomUUID().toString());
        size.setName(name);
        size.setCreatedOn(new Date());
        size.setModifiedOn(new Date());
        return size;
    }

    private void seedProducts() {
        try {
            if (!categoryIds.isEmpty()) {
                Product[] products = {
                        createProduct("AIRism Cotton Áo Thun Dáng Rộng | Tay Lỡ", "Áo thun rộng rãi với chất liệu AIRism Cotton mềm mại, thoáng mát và hút ẩm nhanh; thiết kế tay lỡ trẻ trung, dễ phối đồ, mang lại cảm giác thoải mái suốt cả ngày.", categoryIds.get(0),"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/465185/sub/goods_465185_sub1_3x4.jpg?width=369"),
                        createProduct("Quần Jeans Ống Suông Dáng Rộng", "Quần jeans ống suông rộng rãi với chất liệu denim co giãn nhẹ, bền chắc; phom dáng thoải mái, dễ phối trang phục, mang phong cách năng động, phù hợp mọi hoạt động hàng ngày.", categoryIds.get(1), "https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/sub/vngoods_472491_sub9_3x4.jpg?width=369"),
                        createProduct("AIRism Áo Hoodie Chống UV Kéo Khóa", "Áo khoác dạ dáng dài, màu nổi nhất từ các thương hiệu nổi tiếng", categoryIds.get(0), "https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/456261/sub/goods_456261_sub1_3x4.jpg?width=369"),
                        createProduct("Túi đính cườm nhiều màu", "Túi cầm tay đính cườm và thêu họa tiết. Có quai xách tay đôi. Dây đeo chéo bằng kim loại có thể tháo rời được. Đóng mở bằng khóa nam châm.", categoryIds.get(3), "https://static.zara.net/assets/public/da54/03a3/34e642d59868/20cb5be60769/16594610618-p/16594610618-p.jpg?ts=1752222645226&w=390"),
                        createProduct("Áo Khoác Chống UV Bỏ Túi | Dáng 3D", "Áo khoác chống UV gấp gọn bỏ túi với phom dáng 3D thời thượng; vải siêu nhẹ, thoáng khí, bảo vệ da UPF50+ hiệu quả dưới nắng, tiện lợi mang theo mọi hành trình.", categoryIds.get(0), "https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/sub/goods_475031_sub13_3x4.jpg?width=369"),
                        createProduct("Quần Jeans Ống Loe Rộng Dáng Rũ", "Quần jeans ống loe rộng dáng rũ với chất liệu denim co giãn nhẹ, mềm mại; phom bụng thả tự nhiên, ống loe thướt tha, mang phong cách retro năng động, dễ phối đồ hàng ngày.", categoryIds.get(1), "https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/477333/sub/goods_477333_sub14_3x4.jpg?width=369"),
                        createProduct("Quần Váy Xếp Ly", "Quần giả váy xếp ly với chất liệu vải nhẹ nhàng, mềm mượt; xếp ly đều tăm tắp, phom suông rộng thoáng mát, mang phong cách nữ tính thanh lịch, dễ kết hợp cùng nhiều trang phục.", categoryIds.get(2), "https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/sub/goods_475822_sub14_3x4.jpg?width=369"),
                        createProduct("NISHIKIKOI RING Helios Silver", "Nhẫn bạc 925 Helios Silver từ NISHIKIKOI, thiết kế tối giản hiện đại; bề mặt đánh bóng tinh xảo, form ôm nhẹ vừa vặn, tôn lên nét thanh lịch và cá tính riêng.", categoryIds.get(3), "https://helios.vn/cdn/shop/files/nhan-bac-nam-nu-helisilver-nishikikoi-ring-helios-original-s925_3_900x.jpg?v=1737628434"),
                        createProduct("Stone Lotus Helios Silver", "Nhẫn bạc 925 Helios Silver họa tiết hoa sen chạm khắc tinh xảo; kết hợp đá tự nhiên ánh khói nhẹ, form ôm vừa vặn, tôn lên vẻ thanh thoát, sang trọng và cá tính riêng.", categoryIds.get(3), "https://helios.vn/cdn/shop/files/NhanBacS925StoneLotusHeliosSilverOriginal3_460x.jpg?v=1691739397"),
                        createProduct("Roots Green Helios Silver", "Nhẫn bạc 925 Helios Silver Roots Green kết hợp đá tự nhiên màu xanh rêu; bề mặt đánh bóng tỉ mỉ, form ôm vừa vặn, tôn lên vẻ cá tính, hiện đại và nổi bật.", categoryIds.get(3), "https://helios.vn/cdn/shop/files/NhanBacS925RootsGreenHeliosSilverOriginal_5_460x.jpg?v=1690520839")
                };

                for (Product product : products) {
                    database.productDao().insert(product);
                    productIds.add(product.getId());
                }

                Log.d(TAG, "Đã tạo " + products.length + " sản phẩm");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo products", e);
        }
    }

    private Product createProduct(String name, String description, String categoryId, String imageUrl) {
        Product product = new Product();
        product.setId("prod_" + UUID.randomUUID().toString());
        product.setName(name);
        product.setDescription(description);
        product.setCategoryId(categoryId);
        product.setStatus("Active");
        product.setImageUrl(imageUrl);
        product.setBrandId("brand_default");
        product.setCreatedOn(new Date());
        product.setModifiedOn(new Date());
        return product;
    }

    private void seedProductImages() {
        try {
            if (!productIds.isEmpty()) {
                List<ProductImage> images = new ArrayList<>();

                for (int i = 0; i < productIds.size(); i++) {
                    images.add(createProductImage(productIds.get(i), "https://example.com/images/product" + (i+1) + "_1.jpg"));
                    images.add(createProductImage(productIds.get(i), "https://example.com/images/product" + (i+1) + "_2.jpg"));
                }

                for (ProductImage image : images) {
                    database.productImageDao().insert(image);
                }

                Log.d(TAG, "Đã tạo " + images.size() + " hình ảnh sản phẩm");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo product images", e);
        }
    }

    private ProductImage createProductImage(String productId, String url) {
        ProductImage image = new ProductImage();
        image.setProductId(productId);
        image.setUrl(url);
        return image;
    }

    private void seedProductVariants() {
        List<ProductVariant> variants = new ArrayList<>();

        try {
            if (!productIds.isEmpty() && !colorIds.isEmpty() && !sizeIds.isEmpty()) {

                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(1), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_00_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(4), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_02_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(5), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_07_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(0), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_09_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(6), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_12_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(7), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_15_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(8), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_34_465185_3x4.jpg?width=369"));


                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(0), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(1), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(2), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(3), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(4), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(0), colorIds.get(9), sizeIds.get(5), BigDecimal.valueOf(391000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/465185/item/vngoods_41_465185_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(10), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_10_472491_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(11), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_60_472491_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(12), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_62_472491_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(13), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_64_472491_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(1), colorIds.get(14), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/472491/item/vngoods_69_472491_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(1), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_00_456261_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(0), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_09_456261_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(10), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_10_456261_3x4.jpg?width=369"));


                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(15), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_56_456261_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(16), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_59_456261_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(2), colorIds.get(17), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/456261/item/vngoods_61_456261_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(3), colorIds.get(21), sizeIds.get(2), BigDecimal.valueOf(1599000), 10,"https://static.zara.net/assets/public/6452/256c/81b64bddbe87/cc4e7692c332/16594610618-a2/16594610618-a2.jpg?ts=1752222644684&w=750"));

                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(0), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(1), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(2), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(3), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(4), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(4), colorIds.get(15), sizeIds.get(5), BigDecimal.valueOf(784000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475031/item/goods_56_475031_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(0), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(1), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(2), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(3), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(4), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(20), sizeIds.get(5), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_06_477333_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(0), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(1), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(2), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(3), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(4), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(18), sizeIds.get(5), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_30_477333_3x4.jpg?width=369"));


                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(0), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(1), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(2), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(3), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(4), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(5), colorIds.get(19), sizeIds.get(5), BigDecimal.valueOf(980000), 10,"https://image.uniqlo.com/UQ/ST3/vn/imagesgoods/477333/item/vngoods_63_477333_3x4.jpg?width=369"));


                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(22), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_05_475822_3x4.jpg?width=369"));


                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(0), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_09_475822_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(0), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(1), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(2), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(3), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(4), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));
                variants.add(createProductVariant(productIds.get(6), colorIds.get(23), sizeIds.get(5), BigDecimal.valueOf(588000), 10,"https://image.uniqlo.com/UQ/ST3/AsianCommon/imagesgoods/475822/item/goods_57_475822_3x4.jpg?width=369"));

                variants.add(createProductVariant(productIds.get(7), colorIds.get(24), sizeIds.get(0), BigDecimal.valueOf(1190000), 10,"https://helios.vn/cdn/shop/files/nhan-bac-nam-nu-helisilver-nishikikoi-ring-helios-original-s925_3_900x.jpg?v=1737628434"));
                variants.add(createProductVariant(productIds.get(7), colorIds.get(24), sizeIds.get(1), BigDecimal.valueOf(1190000), 10,"https://helios.vn/cdn/shop/files/nhan-bac-nam-nu-helisilver-nishikikoi-ring-helios-original-s925_3_900x.jpg?v=1737628434"));
                variants.add(createProductVariant(productIds.get(7), colorIds.get(24), sizeIds.get(2), BigDecimal.valueOf(1190000), 10,"https://helios.vn/cdn/shop/files/nhan-bac-nam-nu-helisilver-nishikikoi-ring-helios-original-s925_3_900x.jpg?v=1737628434"));

                variants.add(createProductVariant(productIds.get(8), colorIds.get(24), sizeIds.get(0), BigDecimal.valueOf(795000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925StoneLotusHeliosSilverOriginal3_460x.jpg?v=1691739397"));
                variants.add(createProductVariant(productIds.get(8), colorIds.get(24), sizeIds.get(1), BigDecimal.valueOf(795000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925StoneLotusHeliosSilverOriginal3_460x.jpg?v=1691739397"));
                variants.add(createProductVariant(productIds.get(8), colorIds.get(24), sizeIds.get(2), BigDecimal.valueOf(795000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925StoneLotusHeliosSilverOriginal3_460x.jpg?v=1691739397"));


                variants.add(createProductVariant(productIds.get(9), colorIds.get(24), sizeIds.get(0), BigDecimal.valueOf(1345000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925RootsGreenHeliosSilverOriginal_5_460x.jpg?v=1690520839"));
                variants.add(createProductVariant(productIds.get(9), colorIds.get(24), sizeIds.get(1), BigDecimal.valueOf(1345000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925RootsGreenHeliosSilverOriginal_5_460x.jpg?v=1690520839"));
                variants.add(createProductVariant(productIds.get(9), colorIds.get(24), sizeIds.get(2), BigDecimal.valueOf(1345000), 10,"https://helios.vn/cdn/shop/files/NhanBacS925RootsGreenHeliosSilverOriginal_5_460x.jpg?v=1690520839"));



                for (ProductVariant variant : variants) {
                    database.productVariantDao().insert(variant);
                    variantIds.add(variant.getId());
                }

                Log.d(TAG, "Đã tạo " + variants.size() + " biến thể sản phẩm");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo product variants", e);
        }

        try {
            if (!variantIds.isEmpty()) {
                List<VariantImage> images = new ArrayList<>();

                for (int i = 0; i < variantIds.size() - 1 ; i++) {
                    images.add(createVariantImage(variantIds.get(i), variants.get(i).getImageUrl()));
                }

                for (VariantImage image : images) {
                    database.variantImageDao().insert(image);
                }

                Log.d(TAG, "Đã tạo " + images.size() + " hình ảnh biến thể");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo variant images", e);
        }
    }

    private ProductVariant createProductVariant(String productId, String colorId, String sizeId, BigDecimal price, int stock, String imageUrl) {
        ProductVariant variant = new ProductVariant();
        variant.setId("variant_" + UUID.randomUUID().toString());
        variant.setProductId(productId);
        variant.setColorId(colorId);
        variant.setSizeId(sizeId);
        variant.setPrice(new Money(price, "VND"));
        variant.setQuantityInStock(stock);
        variant.setStatus("Active");
        variant.setImageUrl(imageUrl);
        variant.setCreatedOn(new Date());
        variant.setModifiedOn(new Date());
        return variant;
    }

    private void seedVariantImages() {
        try {
            if (!variantIds.isEmpty()) {
                List<VariantImage> images = new ArrayList<>();

                for (int i = 0; i < Math.min(variantIds.size(), 4); i++) {
                    images.add(createVariantImage(variantIds.get(i), "https://example.com/variant-images/variant" + (i+1) + ".jpg"));
                }

                for (VariantImage image : images) {
                    database.variantImageDao().insert(image);
                }

                Log.d(TAG, "Đã tạo " + images.size() + " hình ảnh biến thể");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo variant images", e);
        }
    }

    private VariantImage createVariantImage(String variantId, String url) {
        VariantImage image = new VariantImage();
        image.setVariantId(variantId);
        image.setUrl(url);
        return image;
    }

    private void seedOrders() {
        try {
            if (!customerIds.isEmpty()) {
                Order[] orders = {
                        createOrder(customerIds.get(0), "Lê Văn Khách", "0123456789",
                                new Address("123", "Đường Lê Lợi", "Phường Bến Nghé", "Quận 1", "TP.HCM"),
                                "Pending", BigDecimal.valueOf(500000)),
                        createOrder(customerIds.get(1), "Phạm Thị Mua", "0987654321",
                                new Address("456", "Đường Nguyễn Huệ", "Phường Bến Thành", "Quận 1", "TP.HCM"),
                                "Completed", BigDecimal.valueOf(750000))
                };

                for (Order order : orders) {
                    database.orderDao().insert(order);
                    orderIds.add(order.getId());
                }

                Log.d(TAG, "Đã tạo " + orders.length + " đơn hàng");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo orders", e);
        }
    }

    private Order createOrder(String customerId, String recipientName, String phone, Address address, String status, BigDecimal total) {
        Order order = new Order();
        order.setId("order_" + UUID.randomUUID().toString());
        order.setCustomerId(customerId);
        order.setRecipientName(recipientName);
        order.setRecipientPhone(phone);
        order.setRecipientAddress(address);
        order.setStatus(status);
        order.setTotalAmount(new Money(total, "VND"));
        order.setPaymentMethod("COD");
        order.setPaymentStatus("Pending");
        order.setOrderDate(new Date());
        order.setCreatedOn(new Date());
        order.setModifiedOn(new Date());
        return order;
    }

    private void seedOrderItems() {
        try {
            if (!orderIds.isEmpty() && !variantIds.isEmpty()) {
                List<OrderItem> items = new ArrayList<>();

                // Đơn hàng 1: 2 items
                if (variantIds.size() >= 2) {
                    items.add(createOrderItem(orderIds.get(0), variantIds.get(0), 2, BigDecimal.valueOf(150000)));
                    items.add(createOrderItem(orderIds.get(0), variantIds.get(1), 1, BigDecimal.valueOf(200000)));
                }

                // Đơn hàng 2: 1 item
                if (orderIds.size() >= 2 && variantIds.size() >= 3) {
                    items.add(createOrderItem(orderIds.get(1), variantIds.get(2), 3, BigDecimal.valueOf(250000)));
                }

                for (OrderItem item : items) {
                    database.orderItemDao().insert(item);
                }

                Log.d(TAG, "Đã tạo " + items.size() + " mục đơn hàng");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo order items", e);
        }
    }

    private OrderItem createOrderItem(String orderId, String variantId, int quantity, BigDecimal unitPrice) {
        OrderItem item = new OrderItem();
        item.setId("orderitem_" + UUID.randomUUID().toString());
        item.setOrderId(orderId);
        item.setProductVariantId(variantId);
        item.setQuantity(quantity);
        item.setUnitPrice(new Money(unitPrice, "VND"));
        item.setTotalPrice(new Money(unitPrice.multiply(BigDecimal.valueOf(quantity)), "VND"));
        item.setCreatedOn(new Date());
        item.setModifiedOn(new Date());
        return item;
    }

    private void seedInvoices() {
        try {
            if (!orderIds.isEmpty() && !employeeIds.isEmpty()) {
                Invoice[] invoices = {
                        createInvoice(orderIds.get(0), BigDecimal.valueOf(500000)),
                        createInvoice(orderIds.get(1), BigDecimal.valueOf(750000))
                };

                for (Invoice invoice : invoices) {
                    database.invoiceDao().insert(invoice);
                    invoiceIds.add(invoice.getId());
                }

                Log.d(TAG, "Đã tạo " + invoices.length + " hóa đơn");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo invoices", e);
        }
    }

    private Invoice createInvoice(String orderId, BigDecimal total) {
        Invoice invoice = new Invoice();
        invoice.setId("invoice_" + UUID.randomUUID().toString());
        invoice.setOrderId(orderId);
        invoice.setInvoiceNumber("INV" + System.currentTimeMillis());
        invoice.setTotalAmount(new Money(total, "VND"));
        invoice.setPaymentStatus("Paid");
        invoice.setInvoiceDate(new Date());
        invoice.setPaymentDate(new Date());
        invoice.setCreatedOn(new Date());
        return invoice;
    }

    private void seedInvoiceItems() {
        try {
            if (!invoiceIds.isEmpty() && !variantIds.isEmpty()) {
                List<InvoiceItem> items = new ArrayList<>();

                // Hóa đơn 1
                if (variantIds.size() >= 2) {
                    items.add(createInvoiceItem(invoiceIds.get(0), variantIds.get(0), 2, BigDecimal.valueOf(150000)));
                    items.add(createInvoiceItem(invoiceIds.get(0), variantIds.get(1), 1, BigDecimal.valueOf(200000)));
                }

                // Hóa đơn 2
                if (invoiceIds.size() >= 2 && variantIds.size() >= 3) {
                    items.add(createInvoiceItem(invoiceIds.get(1), variantIds.get(2), 3, BigDecimal.valueOf(250000)));
                }

                for (InvoiceItem item : items) {
                    database.invoiceItemDao().insert(item);
                }

                Log.d(TAG, "Đã tạo " + items.size() + " mục hóa đơn");
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi tạo invoice items", e);
        }
    }

    private InvoiceItem createInvoiceItem(String invoiceId, String variantId, int quantity, BigDecimal unitPrice) {
        InvoiceItem item = new InvoiceItem();
        item.setId("invoiceitem_" + UUID.randomUUID().toString());
        item.setInvoiceId(invoiceId);
        item.setProductVariantId(variantId);
        item.setQuantity(quantity);
        item.setUnitPrice(new Money(unitPrice, "VND"));
        item.setTotalPrice(new Money(unitPrice.multiply(BigDecimal.valueOf(quantity)), "VND"));
        item.setCreatedOn(new Date());
        return item;
    }
} 