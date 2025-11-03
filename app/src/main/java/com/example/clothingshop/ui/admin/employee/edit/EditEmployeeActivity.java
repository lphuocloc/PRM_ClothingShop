package com.example.clothingshop.ui.admin.employee.edit;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.clothingshop.R;
import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.model.UserStatus;
import java.util.ArrayList;
import java.util.List;

public class EditEmployeeActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private EditText etFirstName, etLastName;
    private Spinner spinnerGender, spinnerPosition, spinnerStatus;
    private Button btnUpdateEmployee;
    private EmployeeRepository employeeRepository;
    private PositionRepository positionRepository;
    private List<Position> positionList = new ArrayList<>();
    private ArrayAdapter<String> positionAdapter;
    private String employeeId;
    private Employee currentEmployee;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_employee);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Sửa nhân viên");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerPosition = findViewById(R.id.spinnerPosition);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnUpdateEmployee = findViewById(R.id.btnCreateEmployee);
        btnUpdateEmployee.setText("Cập nhật nhân viên");

        employeeRepository = new EmployeeRepository(this);
        positionRepository = new PositionRepository(this);

        setupGenderSpinner();
        setupStatusSpinner();
        loadPositions();

        // Nhận id nhân viên từ Intent
        employeeId = getIntent().getStringExtra("employee_id");
        if(employeeId != null) {
            loadEmployeeData(employeeId);
        } else {
            Toast.makeText(this, "Không tìm thấy nhân viên", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnUpdateEmployee.setOnClickListener(v -> updateEmployee());
    }

    private void setupGenderSpinner() {
        String[] genders = {getString(R.string.male), getString(R.string.female), getString(R.string.other)};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);
    }

    private void setupStatusSpinner() {
        UserStatus[] statuses = UserStatus.values();
        List<String> statusNames = new ArrayList<>();
        for (UserStatus status : statuses) {
            statusNames.add(status.getValue());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void loadPositions() {
        positionRepository.getAllPositions(new com.example.clothingshop.data.repository.RepositoryCallback<List<Position>>() {
            @Override
            public void onSuccess(List<Position> positions) {
                runOnUiThread(() -> {
                    positionList.clear();
                    positionList.addAll(positions);
                    List<String> names = new ArrayList<>();
                    for (Position p : positions) names.add(p.getName());
                    positionAdapter = new ArrayAdapter<>(EditEmployeeActivity.this, android.R.layout.simple_spinner_item, names);
                    positionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerPosition.setAdapter(positionAdapter);
                    // Nếu đã có dữ liệu nhân viên thì set lại vị trí
                    if(currentEmployee != null) setEmployeeToForm(currentEmployee);
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(EditEmployeeActivity.this, "Lỗi tải vị trí: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void loadEmployeeData(String id) {
        employeeRepository.getEmployeeById(id, new com.example.clothingshop.data.repository.RepositoryCallback<Employee>() {
            @Override
            public void onSuccess(Employee employee) {
                runOnUiThread(() -> {
                    if(employee == null) {
                        Toast.makeText(EditEmployeeActivity.this, "Không tìm thấy nhân viên", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        currentEmployee = employee;
                        setEmployeeToForm(employee);
                    }
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(EditEmployeeActivity.this, "Lỗi tải nhân viên: " + message, Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private void setEmployeeToForm(Employee employee) {
        etFirstName.setText(employee.getFirstName());
        etLastName.setText(employee.getLastName());
        // Giới tính
        String gender = employee.getGender();
        if(gender != null) {
            for(int i=0; i<spinnerGender.getCount(); i++) {
                if(spinnerGender.getItemAtPosition(i).toString().equalsIgnoreCase(gender)) {
                    spinnerGender.setSelection(i); break;
                }
            }
        }
        // Trạng thái
        String status = employee.getStatus();
        if(status != null) {
            for(int i=0; i<spinnerStatus.getCount(); i++) {
                if(spinnerStatus.getItemAtPosition(i).toString().equalsIgnoreCase(status)) {
                    spinnerStatus.setSelection(i); break;
                }
            }
        }
        // Vị trí
        if(positionList != null && !positionList.isEmpty() && employee.getPositionId() != null) {
            for(int i=0; i<positionList.size(); i++) {
                if(positionList.get(i).getId().equals(employee.getPositionId())) {
                    spinnerPosition.setSelection(i); break;
                }
            }
        }
    }

    private void updateEmployee() {
        if(currentEmployee == null) return;
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString();
        int posIndex = spinnerPosition.getSelectedItemPosition();
        int statusIndex = spinnerStatus.getSelectedItemPosition();
        if (firstName.isEmpty() || lastName.isEmpty() || posIndex < 0 || statusIndex < 0) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        if (positionList.isEmpty() || posIndex >= positionList.size()) {
            Toast.makeText(this, "Vui lòng chọn vị trí hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        String positionId = positionList.get(posIndex).getId();
        UserStatus status = UserStatus.values()[statusIndex];
        currentEmployee.setFirstName(firstName);
        currentEmployee.setLastName(lastName);
        currentEmployee.setGender(gender);
        currentEmployee.setPositionId(positionId);
        currentEmployee.setStatus(status.getValue());
        currentEmployee.setModifiedOn(new java.util.Date());
        btnUpdateEmployee.setEnabled(false);
        employeeRepository.updateEmployee(currentEmployee, new com.example.clothingshop.data.repository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(EditEmployeeActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    btnUpdateEmployee.setEnabled(true);
                    Toast.makeText(EditEmployeeActivity.this, "Lỗi: " + message, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
} 