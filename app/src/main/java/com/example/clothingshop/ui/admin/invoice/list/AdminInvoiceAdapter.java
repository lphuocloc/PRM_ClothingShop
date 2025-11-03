package com.example.clothingshop.ui.admin.invoice.list;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemAdminInvoiceBinding;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.ui.admin.invoice.detail.AdminInvoiceDetailActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminInvoiceAdapter extends RecyclerView.Adapter<AdminInvoiceAdapter.InvoiceVH> {

    public interface InvoiceActionListener { void onDelete(Invoice invoice); }
    private final List<Invoice> invoices = new ArrayList<>();
    private final Context ctx; private final InvoiceActionListener listener;
    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));

    public AdminInvoiceAdapter(Context context, InvoiceActionListener l){ this.ctx=context; this.listener=l; }

    public void setInvoices(List<Invoice> list){ invoices.clear(); if(list!=null) invoices.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override public InvoiceVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType){ ItemAdminInvoiceBinding b = ItemAdminInvoiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false); return new InvoiceVH(b);}    
    @Override public void onBindViewHolder(@NonNull InvoiceVH h,int pos){ h.bind(invoices.get(pos)); }
    @Override public int getItemCount(){ return invoices.size(); }

    class InvoiceVH extends RecyclerView.ViewHolder{
        ItemAdminInvoiceBinding b; InvoiceVH(ItemAdminInvoiceBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Invoice inv){
            b.tvInvoiceNumber.setText("Hoá đơn #"+inv.getInvoiceNumber());
            b.tvPaymentStatus.setText(inv.getPaymentStatus());
            b.tvInvoiceDate.setText(inv.getInvoiceDate()!=null? df.format(inv.getInvoiceDate()):"N/A");
            b.tvTotal.setText(inv.getTotalAmount()!=null? nf.format(inv.getTotalAmount().getAmount()):"0đ");
            b.btnDetail.setOnClickListener(v->{ Intent it = new Intent(ctx, AdminInvoiceDetailActivity.class); it.putExtra("invoice_id", inv.getId()); ctx.startActivity(it);} );
            b.btnDelete.setOnClickListener(v-> { if(listener!=null) listener.onDelete(inv); });
        }
    }
} 