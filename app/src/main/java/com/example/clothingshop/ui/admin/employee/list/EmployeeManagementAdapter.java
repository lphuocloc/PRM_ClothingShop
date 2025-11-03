package com.example.clothingshop.ui.admin.employee.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemEmployeeManagementBinding;
import com.example.clothingshop.domain.model.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeManagementAdapter extends RecyclerView.Adapter<EmployeeManagementAdapter.EmpVH> {

    public interface EmployeeActionListener{ void onEdit(Employee e); void onDelete(Employee e);}    
    private final List<Employee> items = new ArrayList<>();
    private final EmployeeActionListener listener; private final Context ctx;
    public EmployeeManagementAdapter(Context c, EmployeeActionListener l){ this.ctx=c; this.listener=l; }

    public void setItems(List<Employee> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override public EmpVH onCreateViewHolder(@NonNull ViewGroup parent,int viewType){ ItemEmployeeManagementBinding b = ItemEmployeeManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false); return new EmpVH(b);}    
    @Override public void onBindViewHolder(@NonNull EmpVH h,int pos){ h.bind(items.get(pos)); }
    @Override public int getItemCount(){ return items.size(); }

    class EmpVH extends RecyclerView.ViewHolder{
        ItemEmployeeManagementBinding b; EmpVH(ItemEmployeeManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Employee e){
            b.tvName.setText(e.getFullName());
            b.tvEmail.setText(e.getStatus()!=null? e.getStatus(): e.getIdentityId());
            b.btnEdit.setOnClickListener(v-> listener.onEdit(e));
            b.btnDelete.setOnClickListener(v-> listener.onDelete(e));
        }
    }
} 