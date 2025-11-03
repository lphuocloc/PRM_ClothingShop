package com.example.clothingshop.ui.employee.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentEmployeeProfileBinding;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.employee.main.EmployeeMainViewModel;
import com.example.clothingshop.data.repository.PositionRepository;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.domain.usecase.position.GetAllPositionsUseCase;
import java.util.List;

public class EmployeeProfileFragment extends BaseFragment {

    private FragmentEmployeeProfileBinding binding;
    private EmployeeMainViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        // Nothing extra
    }

    @Override
    protected void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> viewModel.logout());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(EmployeeMainViewModel.class);
        viewModel.getCurrentEmployee().observe(getViewLifecycleOwner(), employee -> {
            if (employee!=null) {
                binding.tvName.setText(employee.getFullName());
                binding.tvEmployeeId.setText("Mã NV: "+employee.getId());
                binding.tvGender.setText("Giới tính: "+ (employee.getGender()!=null?employee.getGender():"N/A"));
                binding.tvStatus.setText("Trạng thái: "+ (employee.getStatus()!=null?employee.getStatus():"N/A"));

                // Lấy thông tin chức vụ
                if (employee.getPositionId()!=null) {
                    PositionRepository positionRepository = new PositionRepository(requireContext());
                    GetAllPositionsUseCase getAllPositionsUseCase = new GetAllPositionsUseCase(positionRepository, null);
                    getAllPositionsUseCase.execute(new GetAllPositionsUseCase.UseCaseCallback<List<Position>>() {
                        @Override public void onSuccess(List<Position> result) {
                            String name="N/A";
                            if(result!=null){
                                for(Position p:result){
                                    if(p.getId().equals(employee.getPositionId())){ name=p.getName(); break;}
                                }
                            }
                            binding.tvPosition.setText("Chức vụ: "+name);
                        }
                        @Override public void onError(String message) { binding.tvPosition.setText("Chức vụ: N/A"); }
                    });
                } else {
                    binding.tvPosition.setText("Chức vụ: N/A");
                }
            }
        });
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 