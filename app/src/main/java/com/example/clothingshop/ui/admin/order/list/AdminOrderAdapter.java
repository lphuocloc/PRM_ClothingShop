package com.example.clothingshop.ui.admin.order.list;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemAdminOrderBinding;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.ui.admin.order.detail.AdminOrderDetailActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderVH> {
    public interface OrderActionListener { void onDelete(Order order); }
    private final List<Order> orders = new ArrayList<>();
    private final Context ctx; private final OrderActionListener listener;
    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));

    public AdminOrderAdapter(Context c, OrderActionListener l){ this.ctx=c; this.listener=l; }

    public void setOrders(List<Order> list){ orders.clear(); if(list!=null) orders.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override public OrderVH onCreateViewHolder(@NonNull ViewGroup parent,int viewType){ ItemAdminOrderBinding b = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false); return new OrderVH(b);}    
    @Override public void onBindViewHolder(@NonNull OrderVH h,int pos){ h.bind(orders.get(pos)); }
    @Override public int getItemCount(){ return orders.size(); }

    class OrderVH extends RecyclerView.ViewHolder{
        ItemAdminOrderBinding b; OrderVH(ItemAdminOrderBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Order o){
            String shortId = o.getId()!=null && o.getId().length()>8? o.getId().substring(o.getId().length()-8).toUpperCase():o.getId();
            b.tvOrderId.setText("Đơn #"+shortId);
            b.tvStatus.setText(o.getStatus());
            b.tvCustomer.setText("KH: "+o.getRecipientName());
            b.tvDate.setText(o.getOrderDate()!=null? df.format(o.getOrderDate()):"N/A");
            b.tvTotal.setText(o.getTotalAmount()!=null? nf.format(o.getTotalAmount().getAmount()):"0đ");
            b.btnDetail.setOnClickListener(v->{ Intent it = new Intent(ctx, AdminOrderDetailActivity.class); it.putExtra("order_id", o.getId()); ctx.startActivity(it);} );
            b.btnDelete.setOnClickListener(v-> { if(listener!=null) listener.onDelete(o); });
        }
    }
} 