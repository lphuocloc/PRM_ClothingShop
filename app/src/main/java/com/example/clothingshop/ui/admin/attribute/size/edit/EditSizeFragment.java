package com.example.clothingshop.ui.admin.attribute.size.edit;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentEditSizeBinding;
import com.example.clothingshop.domain.model.Size;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class EditSizeFragment extends BaseFragment {

    private static final String ARG_SIZE_ID = "size_id";
    public static EditSizeFragment newInstance(String id){ EditSizeFragment f=new EditSizeFragment(); Bundle b=new Bundle(); b.putString(ARG_SIZE_ID,id); f.setArguments(b); return f; }

    private FragmentEditSizeBinding binding;
    private EditSizeViewModel viewModel;
    private String sizeId;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){ binding = FragmentEditSizeBinding.inflate(inflater, container,false); return binding.getRoot(); }

    @Override protected void initViews(View view){ sizeId = getArguments()!=null? getArguments().getString(ARG_SIZE_ID):null; }

    @Override protected void setupListeners(){ binding.btnUpdate.setOnClickListener(v -> updateSize()); }

    private void updateSize(){ String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():""; if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên"); return;} else binding.tilName.setError(null); viewModel.updateSize(sizeId, name);}    

    @Override protected void observeViewModel(){ viewModel = new ViewModelProvider(this, new EditSizeViewModel.Factory(requireActivity().getApplication(), sizeId)).get(EditSizeViewModel.class); viewModel.getSize().observe(getViewLifecycleOwner(), this::bindData); viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnUpdate.setEnabled(!l)); viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast); viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(),s->{ if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }}); }

    private void bindData(Size s){ if(s==null) return; binding.etName.setText(s.getName()); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 