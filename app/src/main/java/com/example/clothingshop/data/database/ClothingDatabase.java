package com.example.clothingshop.data.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.clothingshop.data.dao.AdminDao;
import com.example.clothingshop.data.dao.CategoryDao;
import com.example.clothingshop.data.dao.ColorDao;
import com.example.clothingshop.data.dao.CustomerDao;
import com.example.clothingshop.data.dao.EmployeeDao;
import com.example.clothingshop.data.dao.IdentityDao;
import com.example.clothingshop.data.dao.InvoiceDao;
import com.example.clothingshop.data.dao.InvoiceItemDao;
import com.example.clothingshop.data.dao.OrderDao;
import com.example.clothingshop.data.dao.OrderItemDao;
import com.example.clothingshop.data.dao.PositionDao;
import com.example.clothingshop.data.dao.ProductDao;
import com.example.clothingshop.data.dao.ProductImageDao;
import com.example.clothingshop.data.dao.ProductVariantDao;
import com.example.clothingshop.data.dao.SizeDao;
import com.example.clothingshop.data.dao.VariantImageDao;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductImage;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.domain.model.VariantImage;
import com.example.clothingshop.domain.model.chat.ChatMessage;
import com.example.clothingshop.domain.model.chat.FAQItem;
import com.example.clothingshop.domain.model.chat.SizeGuide;

@Database(entities = {
        Admin.class,
        Category.class,
        Color.class,
        Customer.class,
        Employee.class,
        Identity.class,
        Invoice.class,
        InvoiceItem.class,
        Order.class,
        OrderItem.class,
        Position.class,
        Product.class,
        ProductImage.class,
        ProductVariant.class,
        Size.class,
        VariantImage.class,
        ChatMessage.class,
        FAQItem.class,
        SizeGuide.class,
        com.example.clothingshop.domain.model.OrderStatusHistory.class
}, version = 8, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class ClothingDatabase extends RoomDatabase {
    public abstract AdminDao adminDao();
    public abstract CategoryDao categoryDao();
    public abstract ColorDao colorDao();
    public abstract CustomerDao customerDao();
    public abstract EmployeeDao employeeDao();
    public abstract IdentityDao identityDao();
    public abstract InvoiceDao invoiceDao();
    public abstract InvoiceItemDao invoiceItemDao();
    public abstract OrderDao orderDao();
    public abstract OrderItemDao orderItemDao();
    public abstract PositionDao positionDao();
    public abstract ProductDao productDao();
    public abstract ProductImageDao productImageDao();
    public abstract ProductVariantDao productVariantDao();
    public abstract SizeDao sizeDao();
    public abstract VariantImageDao variantImageDao();

    // Chat
    public abstract com.example.clothingshop.data.dao.ChatHistoryDao chatHistoryDao();

    public abstract com.example.clothingshop.data.dao.FAQDao faqDao();

    public abstract com.example.clothingshop.data.dao.SizeGuideDao sizeGuideDao();

    // Order status history
    public abstract com.example.clothingshop.data.dao.OrderStatusHistoryDao orderStatusHistoryDao();
}