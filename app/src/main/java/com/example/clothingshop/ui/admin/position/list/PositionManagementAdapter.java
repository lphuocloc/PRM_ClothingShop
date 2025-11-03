package com.example.clothingshop.ui.admin.position.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemPositionManagementBinding;
import com.example.clothingshop.domain.model.Position;

import java.util.ArrayList;
import java.util.List;

public class PositionManagementAdapter extends RecyclerView.Adapter<PositionManagementAdapter.PosVH> {

    public interface PositionActionListener{ void onEdit(Position p); void onDelete(Position p);}    
    private final List<Position> items = new ArrayList<>();
    private final PositionActionListener listener; private final Context ctx;
    public PositionManagementAdapter(Context c, PositionActionListener l){ this.ctx=c; this.listener=l; }

    public void setItems(List<Position> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override public PosVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType){ ItemPositionManagementBinding b = ItemPositionManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false); return new PosVH(b);}    
    @Override public void onBindViewHolder(@NonNull PosVH h, int pos){ h.bind(items.get(pos)); }
    @Override public int getItemCount(){ return items.size(); }

    class PosVH extends RecyclerView.ViewHolder{
        ItemPositionManagementBinding b; PosVH(ItemPositionManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Position p){ b.tvName.setText(p.getName()); b.tvDesc.setText(p.getDescription()); b.btnEdit.setOnClickListener(v-> listener.onEdit(p)); b.btnDelete.setOnClickListener(v-> listener.onDelete(p)); }
    }
} 