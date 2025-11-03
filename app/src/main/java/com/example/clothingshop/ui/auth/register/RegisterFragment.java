package com.example.clothingshop.ui.auth.register;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fragment xử lý đăng ký người dùng
 */
public class RegisterFragment extends BaseFragment {

    private RegisterViewModel viewModel;
    
    // UI components
    private EditText editTextFirstName;
    private EditText editTextLastName;
    private EditText editTextEmail;
    private EditText editTextPhone;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private EditText editTextHouseNumber;
    
    private TextInputLayout textInputLayoutFirstName;
    private TextInputLayout textInputLayoutLastName;
    private TextInputLayout textInputLayoutEmail;
    private TextInputLayout textInputLayoutPhone;
    private TextInputLayout textInputLayoutPassword;
    private TextInputLayout textInputLayoutConfirmPassword;
    private TextInputLayout textInputLayoutHouseNumber;
    
    private Button buttonRegister;
    private TextView textViewLogin;
    private ProgressBar progressBar;
    
    // Các thành phần mới
    private RadioGroup radioGroupGender;
    private RadioButton radioButtonMale;
    private RadioButton radioButtonFemale;
    private RadioButton radioButtonOther;
    private CheckBox checkBoxUseAddress;
    private View addressContainer;
    
    // Spinner cho địa chỉ
    private Spinner spinnerCity;
    private Spinner spinnerDistrict;
    private Spinner spinnerWard;
    private Spinner spinnerStreet;
    
    // Dữ liệu mẫu cho spinner
    private List<String> cities = Arrays.asList("Hà Nội", "Hồ Chí Minh", "Đà Nẵng", "Hải Phòng", "Cần Thơ");
    private List<String> districts = new ArrayList<>();
    private List<String> wards = new ArrayList<>();
    private List<String> streets = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Khởi tạo ViewModel trước khi gọi super.onViewCreated()
        viewModel = new ViewModelProvider(this, 
                new RegisterViewModel.Factory(requireContext())).get(RegisterViewModel.class);
        
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        // EditText
        editTextFirstName = view.findViewById(R.id.editTextFirstName);
        editTextLastName = view.findViewById(R.id.editTextLastName);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPhone = view.findViewById(R.id.editTextPhone);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        editTextConfirmPassword = view.findViewById(R.id.editTextConfirmPassword);
        editTextHouseNumber = view.findViewById(R.id.editTextHouseNumber);
        
        // TextInputLayout
        textInputLayoutFirstName = view.findViewById(R.id.textInputLayoutFirstName);
        textInputLayoutLastName = view.findViewById(R.id.textInputLayoutLastName);
        textInputLayoutEmail = view.findViewById(R.id.textInputLayoutEmail);
        textInputLayoutPhone = view.findViewById(R.id.textInputLayoutPhone);
        textInputLayoutPassword = view.findViewById(R.id.textInputLayoutPassword);
        textInputLayoutConfirmPassword = view.findViewById(R.id.textInputLayoutConfirmPassword);
        textInputLayoutHouseNumber = view.findViewById(R.id.textInputLayoutHouseNumber);
        
        // Button & TextView
        buttonRegister = view.findViewById(R.id.buttonRegister);
        textViewLogin = view.findViewById(R.id.textViewLogin);
        progressBar = view.findViewById(R.id.progressBar);
        
        // Các thành phần mới
        radioGroupGender = view.findViewById(R.id.radioGroupGender);
        radioButtonMale = view.findViewById(R.id.radioButtonMale);
        radioButtonFemale = view.findViewById(R.id.radioButtonFemale);
        radioButtonOther = view.findViewById(R.id.radioButtonOther);
        
        checkBoxUseAddress = view.findViewById(R.id.checkBoxUseAddress);
        addressContainer = view.findViewById(R.id.addressContainer);
        
        // Spinner
        spinnerCity = view.findViewById(R.id.spinnerCity);
        spinnerDistrict = view.findViewById(R.id.spinnerDistrict);
        spinnerWard = view.findViewById(R.id.spinnerWard);
        spinnerStreet = view.findViewById(R.id.spinnerStreet);
        
        // Thiết lập spinner
        setupSpinners();
        
        // Ẩn container địa chỉ ban đầu
        addressContainer.setVisibility(View.GONE);
    }
    
    private void setupSpinners() {
        // Thiết lập adapter cho spinner thành phố
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, cities);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);
        
        // Thiết lập adapter cho các spinner khác (ban đầu rỗng)
        ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, new ArrayList<>());
        emptyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        
        spinnerDistrict.setAdapter(emptyAdapter);
        spinnerWard.setAdapter(emptyAdapter);
        spinnerStreet.setAdapter(emptyAdapter);
        
        // Thiết lập listener cho spinner thành phố
        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = cities.get(position);
                updateDistricts(selectedCity);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        
        // Thiết lập listener cho spinner quận/huyện
        spinnerDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!districts.isEmpty()) {
                    String selectedDistrict = districts.get(position);
                    updateWards(selectedDistrict);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        
        // Thiết lập listener cho spinner phường/xã
        spinnerWard.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!wards.isEmpty()) {
                    String selectedWard = wards.get(position);
                    updateStreets(selectedWard);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }
    
    private void updateDistricts(String city) {
        // Trong thực tế, bạn sẽ lấy dữ liệu từ API hoặc cơ sở dữ liệu
        // Đây chỉ là dữ liệu mẫu
        districts.clear();
        if ("Hà Nội".equals(city)) {
            districts.addAll(Arrays.asList("Ba Đình", "Hoàn Kiếm", "Hai Bà Trưng", "Đống Đa", "Cầu Giấy"));
        } else if ("Hồ Chí Minh".equals(city)) {
            districts.addAll(Arrays.asList("Quận 1", "Quận 2", "Quận 3", "Quận 4", "Quận 5"));
        } else {
            districts.addAll(Arrays.asList("Quận 1", "Quận 2", "Quận 3"));
        }
        
        // Cập nhật adapter
        ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, districts);
        districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDistrict.setAdapter(districtAdapter);
        
        // Xóa dữ liệu của các spinner phụ thuộc
        wards.clear();
        streets.clear();
    }
    
    private void updateWards(String district) {
        // Trong thực tế, bạn sẽ lấy dữ liệu từ API hoặc cơ sở dữ liệu
        wards.clear();
        if (district.startsWith("Quận")) {
            wards.addAll(Arrays.asList("Phường 1", "Phường 2", "Phường 3", "Phường 4", "Phường 5"));
        } else {
            wards.addAll(Arrays.asList("Phường A", "Phường B", "Phường C"));
        }
        
        // Cập nhật adapter
        ArrayAdapter<String> wardAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, wards);
        wardAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWard.setAdapter(wardAdapter);
        
        // Xóa dữ liệu của các spinner phụ thuộc
        streets.clear();
    }
    
    private void updateStreets(String ward) {
        // Trong thực tế, bạn sẽ lấy dữ liệu từ API hoặc cơ sở dữ liệu
        streets.clear();
        if (ward.startsWith("Phường 1") || ward.startsWith("Phường A")) {
            streets.addAll(Arrays.asList("Đường 1", "Đường 2", "Đường 3"));
        } else {
            streets.addAll(Arrays.asList("Đường X", "Đường Y", "Đường Z"));
        }
        
        // Cập nhật adapter
        ArrayAdapter<String> streetAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, streets);
        streetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStreet.setAdapter(streetAdapter);
    }

    @Override
    protected void setupListeners() {
        buttonRegister.setOnClickListener(v -> attemptRegister());
        
        textViewLogin.setOnClickListener(v -> {
            // Nếu đang ở trong LoginActivity (được gọi từ LoginActivity)
            if (getActivity() instanceof LoginActivity) {
                getActivity().getSupportFragmentManager().popBackStack();
            } else {
                // Nếu được gọi từ RegisterActivity
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });
        
        checkBoxUseAddress.setOnCheckedChangeListener((buttonView, isChecked) -> {
            addressContainer.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) {
                // Xóa lỗi khi không sử dụng địa chỉ
                textInputLayoutHouseNumber.setError(null);
            }
        });
    }

    @Override
    protected void observeViewModel() {
        // Quan sát trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            buttonRegister.setEnabled(!isLoading);
        });
        
        // Quan sát thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                showToast(errorMessage);
                viewModel.clearError();
            }
        });
        
        // Quan sát kết quả đăng ký
        viewModel.getIsRegistrationSuccessful().observe(getViewLifecycleOwner(), isSuccess -> {
            if (isSuccess) {
                showToast(getString(R.string.registration_success));
                
                // Chuyển về màn hình đăng nhập
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }
    
    private void attemptRegister() {
        // Lấy giá trị từ các trường nhập liệu
        String firstName = editTextFirstName.getText().toString().trim();
        String lastName = editTextLastName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();
        
        // Lấy giới tính đã chọn
        String gender = "UNSPECIFIED";
        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        if (selectedGenderId == R.id.radioButtonMale) {
            gender = "MALE";
        } else if (selectedGenderId == R.id.radioButtonFemale) {
            gender = "FEMALE";
        } else if (selectedGenderId == R.id.radioButtonOther) {
            gender = "OTHER";
        }
        
        clearErrors();
        
        if (validateInput(firstName, lastName, email, phone, password, confirmPassword)) {
            // Tạo đối tượng Address nếu người dùng chọn thêm địa chỉ
            Address address = null;
            if (checkBoxUseAddress.isChecked()) {
                String houseNumber = editTextHouseNumber.getText().toString().trim();
                
                // Kiểm tra số nhà nếu người dùng chọn sử dụng địa chỉ
                if (houseNumber.isEmpty()) {
                    textInputLayoutHouseNumber.setError(getString(R.string.house_number_required));
                    return;
                }
                
                String city = spinnerCity.getSelectedItem() != null ? spinnerCity.getSelectedItem().toString() : "";
                String district = spinnerDistrict.getSelectedItem() != null ? spinnerDistrict.getSelectedItem().toString() : "";
                String ward = spinnerWard.getSelectedItem() != null ? spinnerWard.getSelectedItem().toString() : "";
                String street = spinnerStreet.getSelectedItem() != null ? spinnerStreet.getSelectedItem().toString() : "";
                
                address = new Address();
                address.setHouseNumber(houseNumber);
                address.setStreet(street);
                address.setWard(ward);
                address.setDistrict(district);
                address.setCity(city);
            }
            
            // Gọi ViewModel để đăng ký
            viewModel.register(firstName, lastName, email, phone, password, address);
        }
    }
    
    private boolean validateInput(String firstName, String lastName, String email, String phone,
                                 String password, String confirmPassword) {
        boolean isValid = true;
        
        // Kiểm tra firstName
        if (firstName.isEmpty()) {
            textInputLayoutFirstName.setError(getString(R.string.fullname_required));
            isValid = false;
        }
        
        // Kiểm tra lastName
        if (lastName.isEmpty()) {
            textInputLayoutLastName.setError(getString(R.string.fullname_required));
            isValid = false;
        }
        
        // Kiểm tra email
        if (email.isEmpty()) {
            textInputLayoutEmail.setError(getString(R.string.email_required));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            textInputLayoutEmail.setError(getString(R.string.invalid_email));
            isValid = false;
        }
        
        // Kiểm tra số điện thoại (không bắt buộc)
        if (!phone.isEmpty() && !phone.matches("\\d{10,11}")) {
            textInputLayoutPhone.setError(getString(R.string.invalid_phone));
            isValid = false;
        }
        
        // Kiểm tra mật khẩu
        if (password.isEmpty()) {
            textInputLayoutPassword.setError(getString(R.string.password_required));
            isValid = false;
        }
        
        // Kiểm tra xác nhận mật khẩu
        if (confirmPassword.isEmpty()) {
            textInputLayoutConfirmPassword.setError(getString(R.string.password_required));
            isValid = false;
        } else if (!confirmPassword.equals(password)) {
            textInputLayoutConfirmPassword.setError(getString(R.string.passwords_not_match));
            isValid = false;
        }
        
        return isValid;
    }
    
    private void clearErrors() {
        textInputLayoutFirstName.setError(null);
        textInputLayoutLastName.setError(null);
        textInputLayoutEmail.setError(null);
        textInputLayoutPhone.setError(null);
        textInputLayoutPassword.setError(null);
        textInputLayoutConfirmPassword.setError(null);
        textInputLayoutHouseNumber.setError(null);
    }
    
    @Override
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }
} 