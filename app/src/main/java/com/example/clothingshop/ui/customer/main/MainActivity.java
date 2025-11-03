package com.example.clothingshop.ui.customer.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.databinding.ActivityMainBinding;
import com.example.clothingshop.ui.customer.category.CategoryListFragment;
import com.example.clothingshop.ui.customer.cart.CartActivity;
import com.example.clothingshop.ui.customer.cart.CartViewModel;
import com.example.clothingshop.ui.customer.main.HomeFragment;
import com.example.clothingshop.ui.customer.profile.CustomerProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.badge.BadgeDrawable;

public class MainActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private CartViewModel cartViewModel;
    private FragmentManager fragmentManager;
    private TextView cartBadge;
    private View cartActionView;
    private BadgeDrawable chatBadge;
    
    // BroadcastReceiver để lắng nghe sự kiện refresh cart badge
    private final BroadcastReceiver cartBadgeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("com.example.clothingshop.REFRESH_CART_BADGE".equals(intent.getAction())) {
                android.util.Log.d("MainActivity", "Received cart badge refresh broadcast");
                refreshCartBadge();
            }
        }
    };

    private final BroadcastReceiver chatBadgeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!chatBadge.isVisible()) {
                chatBadge.setVisible(true);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        cartViewModel = new ViewModelProvider(this, 
                new CartViewModel.Factory(this)).get(CartViewModel.class);
        fragmentManager = getSupportFragmentManager();

        setupToolbar();
        setupBottomNavigation();
        observeCartItems();
        
        // Mặc định hiển thị Home Fragment khi khởi động
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ClothingShop");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
        
        // Setup cart badge
        MenuItem cartMenuItem = menu.findItem(R.id.action_cart);
        cartActionView = cartMenuItem.getActionView();
        
        if (cartActionView != null) {
            cartBadge = cartActionView.findViewById(R.id.cart_badge);
            View cartIcon = cartActionView.findViewById(R.id.cart_icon);
            
            cartIcon.setOnClickListener(v -> {
                Intent intent = CartActivity.createIntent(this);
                startActivity(intent);
            });
            
            // Ngay sau khi setup badge, load lại cart items để update badge
            refreshCartBadge();
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_cart) {
            Intent intent = CartActivity.createIntent(this);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void observeCartItems() {
        cartViewModel.getCartItems().observe(this, cartItems -> {
            int itemCount = cartItems != null ? cartItems.size() : 0;
            android.util.Log.d("MainActivity", "Cart items count: " + itemCount);
            updateCartBadge(itemCount);
        });
        
        // Load cart items ngay lập tức khi khởi tạo
        refreshCartBadge();
    }

    private void updateCartBadge(int count) {
        android.util.Log.d("MainActivity", "Updating cart badge: " + count + ", badge view: " + (cartBadge != null));
        
        if (cartBadge != null) {
            if (count > 0) {
                cartBadge.setVisibility(View.VISIBLE);
                cartBadge.setText(String.valueOf(count));
                android.util.Log.d("MainActivity", "Badge visible with count: " + count);
            } else {
                cartBadge.setVisibility(View.GONE);
                android.util.Log.d("MainActivity", "Badge hidden");
            }
        } else {
            android.util.Log.w("MainActivity", "Cart badge is null, cannot update");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        android.util.Log.d("MainActivity", "onResume - refreshing cart");
        // Register broadcast receiver
        IntentFilter filter = new IntentFilter("com.example.clothingshop.REFRESH_CART_BADGE");
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(cartBadgeReceiver, filter, android.content.Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(cartBadgeReceiver, filter);
        }
        
        // Refresh cart items khi activity được resume
        refreshCartBadge();
        
        // Thêm một lần refresh nữa sau khi activity đã hiển thị hoàn toàn
        binding.getRoot().post(() -> {
            android.util.Log.d("MainActivity", "Post-layout cart refresh");
            refreshCartBadge();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister broadcast receiver
        try {
            unregisterReceiver(cartBadgeReceiver);
        } catch (IllegalArgumentException e) {
            // Receiver không được register, ignore
            android.util.Log.d("MainActivity", "Receiver not registered");
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        android.util.Log.d("MainActivity", "onStart - refreshing cart");
        // Refresh cart items khi activity start
        refreshCartBadge();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Khi window được focus lại (ví dụ từ activity khác), refresh cart
        if (hasFocus && cartViewModel != null) {
            android.util.Log.d("MainActivity", "Window regained focus - refreshing cart");
            
            // Refresh ngay lập tức với force refresh để bỏ qua cache
            cartViewModel.loadCartItems(true);
            
            // Và refresh lại sau một khoảng thời gian ngắn để đảm bảo dữ liệu đã được cập nhật
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                android.util.Log.d("MainActivity", "Delayed refresh after regaining focus");
                refreshCartBadge();
            }, 300);
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnNavigationItemSelectedListener(this);
        
        // Đảm bảo Home được chọn mặc định
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_home);
        
        // After bottom navigation setup
        chatBadge = binding.bottomNavigation.getOrCreateBadge(R.id.navigation_chat);
        chatBadge.setVisible(false);
        // register receiver for chat badge
        android.content.IntentFilter chatFilter = new android.content.IntentFilter("com.example.clothingshop.ORDER_STATUS_CHANGED");
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(chatBadgeReceiver, chatFilter, android.content.Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(chatBadgeReceiver, chatFilter);
        }
        
        android.util.Log.d("MainActivity", "Bottom navigation setup completed");
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            fragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        int itemId = item.getItemId();

        if (itemId == R.id.navigation_home) {
            fragment = new HomeFragment();
            android.util.Log.d("MainActivity", "Navigating to Home");
        } else if (itemId == R.id.navigation_category) {
            fragment = new CategoryListFragment();
            android.util.Log.d("MainActivity", "Navigating to Category");
        } else if (itemId == R.id.navigation_profile) {
            fragment = new CustomerProfileFragment();
            android.util.Log.d("MainActivity", "Navigating to Profile");
        } else if (itemId == R.id.navigation_chat) {
            fragment = new com.example.clothingshop.ui.customer.chat.ChatBotFragment();
            android.util.Log.d("MainActivity", "Navigating to Chat");
        }

        boolean success = loadFragment(fragment);
        android.util.Log.d("MainActivity", "Fragment loaded: " + success);

        // when open chat, hide badge
        if (itemId == R.id.navigation_chat) {
            if (chatBadge != null) chatBadge.setVisible(false);
        }

        return success;
    }
    
    /**
     * Phương thức để chuyển đến CategoryListFragment
     * Được gọi từ HomeFragment khi người dùng nhấn "View All Categories"
     */
    public void loadCategoryFragment() {
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_category);
    }

    @Override
    public void onBackPressed() {
        // Nếu không phải là Home Fragment, chuyển về Home Fragment khi nhấn nút back
        if (binding.bottomNavigation.getSelectedItemId() != R.id.navigation_home) {
            binding.bottomNavigation.setSelectedItemId(R.id.navigation_home);
        } else {
            super.onBackPressed();
        }
    }

    /**
     * Phương thức public để refresh cart badge
     * Có thể được gọi từ các activity/fragment khác
     */
    public void refreshCartBadge() {
        android.util.Log.d("MainActivity", "refreshCartBadge called");
        if (cartViewModel != null) {
            // Đảm bảo chạy trên main thread
            runOnUiThread(() -> {
                // Buộc làm mới dữ liệu từ SharedPreferences
                cartViewModel.loadCartItems(true);
                
                // Đảm bảo badge được cập nhật sau một khoảng thời gian ngắn
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    android.util.Log.d("MainActivity", "Delayed cart refresh");
                    cartViewModel.loadCartItems(true);
                }, 500); // Delay 500ms để đảm bảo dữ liệu đã được cập nhật
            });
        } else {
            android.util.Log.e("MainActivity", "cartViewModel is null");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try{ unregisterReceiver(chatBadgeReceiver);}catch(Exception ignored){}
    }
} 