package com.example.clothingshop.ui.customer.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.ui.customer.main.MainActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Activity để chỉnh sửa thông tin hồ sơ khách hàng
 */
public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";

    // UI Components
    private ImageView imageViewProfile;
    private TextInputEditText editTextFirstName, editTextLastName, editTextEmail, editTextPhone;
    private RadioGroup radioGroupGender;
    private RadioButton radioButtonMale, radioButtonFemale, radioButtonOther;
    private CheckBox checkBoxUseAddress;
    private LinearLayout addressContainer;
    private Spinner spinnerCity, spinnerDistrict, spinnerWard, spinnerStreet;
    private TextInputEditText editTextHouseNumber;
    private Button buttonSave;

    // ViewModels
    private CustomerProfileViewModel profileViewModel;

    // Current customer data
    private Customer currentCustomer;
    private Identity currentIdentity;

    // Address data arrays
    private String[] cities = {"Hà Nội", "Hồ Chí Minh", "Đà Nẵng", "Hải Phòng", "Cần Thơ"};
    private String[] districts = {"Quận 1", "Quận 2", "Quận 3", "Quận 4", "Quận 5"};
    private String[] wards = {"Phường 1", "Phường 2", "Phường 3", "Phường 4", "Phường 5"};
    private String[] streets = {"Nguyễn Huệ", "Lê Lợi", "Trần Hưng Đạo", "Lý Thường Kiệt", "Hai Bà Trưng"};

    // Image picker launcher
    private androidx.activity.result.ActivityResultLauncher<String> imagePickerLauncher;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        setupToolbar();
        initViews();
        setupViewModels();
        setupSpinners();
        setupListeners();
        loadCurrentProfile();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Chỉnh sửa hồ sơ");
        }
    }

    private void initViews() {
        imageViewProfile = findViewById(R.id.imageViewProfile);
        editTextFirstName = findViewById(R.id.editTextFirstName);
        editTextLastName = findViewById(R.id.editTextLastName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        radioButtonMale = findViewById(R.id.radioButtonMale);
        radioButtonFemale = findViewById(R.id.radioButtonFemale);
        radioButtonOther = findViewById(R.id.radioButtonOther);
        checkBoxUseAddress = findViewById(R.id.checkBoxUseAddress);
        addressContainer = findViewById(R.id.addressContainer);
        spinnerCity = findViewById(R.id.spinnerCity);
        spinnerDistrict = findViewById(R.id.spinnerDistrict);
        spinnerWard = findViewById(R.id.spinnerWard);
        spinnerStreet = findViewById(R.id.spinnerStreet);
        editTextHouseNumber = findViewById(R.id.editTextHouseNumber);
        buttonSave = findViewById(R.id.buttonSave);
    }

    private void setupViewModels() {
        profileViewModel = new ViewModelProvider(this).get(CustomerProfileViewModel.class);
        
        // Observe profile data
        profileViewModel.getCustomerProfile().observe(this, customer -> {
            if (customer != null) {
                Log.d(TAG, "Customer profile loaded: " + customer.getFirstName() + " " + customer.getLastName());
                currentCustomer = customer;
                populateFields(customer);
            }
        });
        
        // Observe identity data
        profileViewModel.getCurrentIdentity().observe(this, identity -> {
            if (identity != null) {
                Log.d(TAG, "Identity loaded - Email: " + identity.getEmail() + ", Phone: " + identity.getPhoneNumber());
                currentIdentity = identity;
                // Cập nhật các trường thông tin từ identity
                if (identity.getEmail() != null && !identity.getEmail().isEmpty()) {
                    editTextEmail.setText(identity.getEmail());
                }
                if (identity.getPhoneNumber() != null && !identity.getPhoneNumber().isEmpty()) {
                    editTextPhone.setText(identity.getPhoneNumber());
                }
            } else {
                Log.e(TAG, "Identity is null");
            }
        });

        // Observe loading state
        profileViewModel.getIsLoading().observe(this, isLoading -> {
            buttonSave.setEnabled(!isLoading);
            if (isLoading) {
                buttonSave.setText("Đang lưu...");
            } else {
                buttonSave.setText("Lưu thay đổi");
            }
        });

        // Observe error messages
        profileViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Log.e(TAG, "Error: " + error);
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSpinners() {
        // Setup City Spinner
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, cities);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);

        // Setup District Spinner
        ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, districts);
        districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDistrict.setAdapter(districtAdapter);

        // Setup Ward Spinner
        ArrayAdapter<String> wardAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, wards);
        wardAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWard.setAdapter(wardAdapter);

        // Setup Street Spinner
        ArrayAdapter<String> streetAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, streets);
        streetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStreet.setAdapter(streetAdapter);
    }

    private void setupListeners() {
        // Khởi tạo launcher chọn ảnh
        imagePickerLauncher = registerForActivityResult(
                new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        com.example.clothingshop.ui.common.util.ImageUtils.loadImageFromUri(this, uri, imageViewProfile);
                    }
                });

        checkBoxUseAddress.setOnCheckedChangeListener((buttonView, isChecked) -> {
            addressContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        buttonSave.setOnClickListener(v -> saveProfile());

        imageViewProfile.setOnClickListener(v -> {
            // Mở gallery để chọn ảnh
            imagePickerLauncher.launch("image/*");
        });
    }

    private void loadCurrentProfile() {
        Log.d(TAG, "Loading current profile...");
        profileViewModel.loadCustomerProfile();
    }

    private void populateFields(Customer customer) {
        if (customer.getFirstName() != null) {
            editTextFirstName.setText(customer.getFirstName());
        }
        if (customer.getLastName() != null) {
            editTextLastName.setText(customer.getLastName());
        }
        
        // Set gender
        if (customer.getGender() != null) {
            switch (customer.getGender().toLowerCase()) {
                case "male":
                case "nam":
                    radioButtonMale.setChecked(true);
                    break;
                case "female":
                case "nữ":
                    radioButtonFemale.setChecked(true);
                    break;
                default:
                    radioButtonOther.setChecked(true);
                    break;
            }
        }

        // Populate address if exists
        Address address = customer.getAddress();
        if (address != null && address.getCity() != null) {
            checkBoxUseAddress.setChecked(true);
            addressContainer.setVisibility(View.VISIBLE);
            
            // Set city
            for (int i = 0; i < cities.length; i++) {
                if (cities[i].equals(address.getCity())) {
                    spinnerCity.setSelection(i);
                    break;
                }
            }
            
            // Set district
            if (address.getDistrict() != null) {
                for (int i = 0; i < districts.length; i++) {
                    if (districts[i].equals(address.getDistrict())) {
                        spinnerDistrict.setSelection(i);
                        break;
                    }
                }
            }
            
            // Set ward
            if (address.getWard() != null) {
                for (int i = 0; i < wards.length; i++) {
                    if (wards[i].equals(address.getWard())) {
                        spinnerWard.setSelection(i);
                        break;
                    }
                }
            }
            
            // Set street
            if (address.getStreet() != null) {
                for (int i = 0; i < streets.length; i++) {
                    if (streets[i].equals(address.getStreet())) {
                        spinnerStreet.setSelection(i);
                        break;
                    }
                }
            }
            
            // Set house number
            if (address.getHouseNumber() != null) {
                editTextHouseNumber.setText(address.getHouseNumber());
            }
        }
    }

    private void saveProfile() {
        if (!validateInput()) {
            return;
        }

        String firstName = editTextFirstName.getText().toString().trim();
        String lastName = editTextLastName.getText().toString().trim();
        String phoneNumber = editTextPhone.getText().toString().trim();
        
        // Set gender
        String gender = "Nam";
        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        if (selectedGenderId == R.id.radioButtonMale) {
            gender = "Nam";
        } else if (selectedGenderId == R.id.radioButtonFemale) {
            gender = "Nữ";
        } else {
            gender = "Khác";
        }

        // Create address if checked
        Address address = null;
        if (checkBoxUseAddress.isChecked()) {
            address = new Address();
            address.setCity(cities[spinnerCity.getSelectedItemPosition()]);
            address.setDistrict(districts[spinnerDistrict.getSelectedItemPosition()]);
            address.setWard(wards[spinnerWard.getSelectedItemPosition()]);
            address.setStreet(streets[spinnerStreet.getSelectedItemPosition()]);
            address.setHouseNumber(editTextHouseNumber.getText().toString().trim());
        }

        Log.d(TAG, "Saving profile - First Name: " + firstName + ", Last Name: " + lastName + ", Gender: " + gender);
        
        // Cập nhật thông tin cơ bản
        profileViewModel.updateProfile(firstName, lastName, gender, address);
        
        // Cập nhật số điện thoại nếu có thay đổi và khác rỗng
        if (!phoneNumber.isEmpty()) {
            boolean shouldUpdatePhone = false;
            
            if (currentIdentity == null) {
                Log.d(TAG, "Current identity is null, updating phone");
                shouldUpdatePhone = true;
            } else if (!phoneNumber.equals(currentIdentity.getPhoneNumber())) {
                Log.d(TAG, "Phone number changed: " + currentIdentity.getPhoneNumber() + " -> " + phoneNumber);
                shouldUpdatePhone = true;
            }
            
            if (shouldUpdatePhone) {
                Log.d(TAG, "Updating phone number to: " + phoneNumber);
                profileViewModel.updatePhoneNumber(phoneNumber);
            }
        }
        
        Toast.makeText(this, "Đã lưu thông tin thành công!", Toast.LENGTH_SHORT).show();

        // Chuyển URI avatar (nếu có) sang ViewModel để xử lý upload/lưu trữ
        if (selectedImageUri != null) {
            profileViewModel.setAvatarUri(selectedImageUri);
        }

        // Navigate back to profile
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("navigate_to", "profile");
        startActivity(intent);
        finish();
    }

    private boolean validateInput() {
        String firstName = editTextFirstName.getText().toString().trim();
        String lastName = editTextLastName.getText().toString().trim();
        String phoneNumber = editTextPhone.getText().toString().trim();

        if (firstName.isEmpty()) {
            editTextFirstName.setError("Vui lòng nhập tên");
            editTextFirstName.requestFocus();
            return false;
        }

        if (lastName.isEmpty()) {
            editTextLastName.setError("Vui lòng nhập họ");
            editTextLastName.requestFocus();
            return false;
        }
        
        // Kiểm tra số điện thoại hợp lệ (nếu không rỗng)
        if (!phoneNumber.isEmpty() && !isValidPhoneNumber(phoneNumber)) {
            editTextPhone.setError("Số điện thoại không hợp lệ");
            editTextPhone.requestFocus();
            return false;
        }

        if (checkBoxUseAddress.isChecked()) {
            String houseNumber = editTextHouseNumber.getText().toString().trim();
            if (houseNumber.isEmpty()) {
                editTextHouseNumber.setError("Vui lòng nhập số nhà");
                editTextHouseNumber.requestFocus();
                return false;
            }
        }

        return true;
    }
    
    // Kiểm tra số điện thoại hợp lệ
    private boolean isValidPhoneNumber(String phoneNumber) {
        // Kiểm tra định dạng số điện thoại Việt Nam
        // Bắt đầu bằng 0 và có 10 chữ số
        // Hoặc bắt đầu bằng +84 và có 9 chữ số sau +84
        return phoneNumber.matches("^(0[0-9]{9}|\\+84[0-9]{9})$");
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
} 