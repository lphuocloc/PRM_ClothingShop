package com.example.clothingshop.ui.admin.employee.create;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.clothingshop.R;
import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.usecase.employee.CreateEmployeeUseCase;
import com.example.clothingshop.ui.admin.employee.list.EmployeeManagementActivity;

import java.util.ArrayList;
import java.util.List;

public class CreateEmployeeActivity extends AppCompatActivity {
    private EditText etFirstName, etLastName;
    private Spinner spinnerGender, spinnerPosition, spinnerStatus;
    private Button btnCreateEmployee;
    private Toolbar toolbar;

    private PositionRepository positionRepository;
    private CreateEmployeeUseCase createEmployeeUseCase;
    private List<Position> positionList = new ArrayList<>();
    private ArrayAdapter<String> positionAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_employee);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerPosition = findViewById(R.id.spinnerPosition);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnCreateEmployee = findViewById(R.id.btnCreateEmployee);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar()!=null){
            getSupportActionBar().setTitle("Tạo nhân viên");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        positionRepository = new PositionRepository(this);
        createEmployeeUseCase = new CreateEmployeeUseCase(new EmployeeRepository(this), positionRepository);

        setupGenderSpinner();
        setupStatusSpinner();
        loadPositions();

        btnCreateEmployee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createEmployee();
            }
        });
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
                    positionAdapter = new ArrayAdapter<>(CreateEmployeeActivity.this, android.R.layout.simple_spinner_item, names);
                    positionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerPosition.setAdapter(positionAdapter);
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(CreateEmployeeActivity.this, "Lỗi tải vị trí: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void createEmployee() {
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

        btnCreateEmployee.setEnabled(false);
        createEmployeeUseCase.execute(positionId, firstName, lastName, gender, status, new CreateEmployeeUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(CreateEmployeeActivity.this, "Tạo nhân viên thành công", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    btnCreateEmployee.setEnabled(true);
                    Toast.makeText(CreateEmployeeActivity.this, "Lỗi: " + message, Toast.LENGTH_SHORT).show();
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