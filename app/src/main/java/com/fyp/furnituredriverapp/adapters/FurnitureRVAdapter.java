package com.fyp.furnituredriverapp.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Paint;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.fyp.furnituredriverapp.R;
import com.fyp.furnituredriverapp.models.FurnitureModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;


public class FurnitureRVAdapter extends RecyclerView.Adapter<FurnitureRVAdapter.Item_Furniture> {

    private static final String SummaryTAG = "SummaryActivity";
    private Activity activity;
    private List<FurnitureModel> furnitureModelList;

    public FurnitureRVAdapter(Activity activity, List<FurnitureModel> furnitureModelList) {
        this.activity = activity;
        this.furnitureModelList = furnitureModelList;
    }

    @NonNull
    @Override
    public Item_Furniture onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.item_furniture, parent,false);
        return new Item_Furniture(view);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onBindViewHolder(@NonNull Item_Furniture holder, final int position) {
        FurnitureModel item = furnitureModelList.get(position);
        if (item != null) {
            holder.furnitureNameTV.setText(item.getFurnitureName());
            holder.furnitureQtyTV.setText("Qty: " + item.getFurnitureQty());
            holder.furnitureWeightTV.setText("We: " + item.getFurnitureWeight());
            holder.furnitureLengthTV.setText("Le: " + item.getFurnitureLength());
            holder.furnitureHeightTV.setText("He: " + item.getFurnitureHeight());
            holder.furnitureWidthTV.setText("Wi: " + item.getFurnitureWidth());
            Glide.with(activity).load(item.getFurnitureImage()).placeholder(R.drawable.placeholder).into(holder.furnitureImageIV);
            Boolean isAssemblyRequired = item.getAssemblyRequired();
            if (isAssemblyRequired) {
                holder.furnitureAssemblyTV.setText("Assemble");
                holder.furnitureAssemblyTV.setTextColor(ContextCompat.getColor(activity, R.color.colorAccent));
                holder.furnitureAssemblyTV.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check, 0);
            } else {
                holder.furnitureAssemblyTV.setText("Assemble");
                holder.furnitureAssemblyTV.setPaintFlags(holder.furnitureAssemblyTV.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }
        }
    }

    @Override
    public int getItemCount() {
        return furnitureModelList.size();
    }

    public class Item_Furniture extends RecyclerView.ViewHolder {

        private AppCompatTextView furnitureNameTV, furnitureQtyTV, furnitureWeightTV, furnitureWidthTV,
                furnitureLengthTV, furnitureHeightTV, furnitureAssemblyTV;
        private ImageView furnitureImageIV;
        private LinearLayout infoLL;
        private CoordinatorLayout mainCL;

        public Item_Furniture(@NonNull View itemView) {
            super(itemView);
            furnitureNameTV = itemView.findViewById(R.id.item_furnitureNameTV);
            furnitureQtyTV = itemView.findViewById(R.id.item_qtyTV);
            furnitureWeightTV = itemView.findViewById(R.id.item_weightTV);
            furnitureWidthTV = itemView.findViewById(R.id.item_widthTV);
            furnitureLengthTV = itemView.findViewById(R.id.item_lengthTV);
            furnitureHeightTV = itemView.findViewById(R.id.item_heightTV);
            furnitureImageIV = itemView.findViewById(R.id.item_furnitureIV);
            furnitureAssemblyTV = itemView.findViewById(R.id.item_assemblyTV);
            infoLL = itemView.findViewById(R.id.item_infoLL);
            mainCL = itemView.findViewById(R.id.item_mainCL);
        }
    }
}
