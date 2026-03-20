package com.sparkleserv.sargujapolice.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sparkleserv.sargujapolice.Listners.CardListener;
import com.sparkleserv.sargujapolice.R;
import java.util.ArrayList;
public class IconsAdapter extends RecyclerView.Adapter<IconsAdapter.IconsViewHolder> {
    private Context mContext;
    ArrayList<String> titleList;
    ArrayList<Integer> iconList;
    private CardListener mCardLsitner;
    public IconsAdapter(ArrayList<Integer> iconList, ArrayList<String> titleList, Context mContext) {
        this.iconList = iconList;
        this.titleList = titleList;
        this.mContext =mContext;
    }
    @Override
    public IconsViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v= LayoutInflater.from(parent.getContext()).inflate(R.layout.icons_row,parent,false);
        IconsViewHolder viewHolder=new IconsViewHolder(v);
        return viewHolder;
    }
    @Override
    public void onBindViewHolder(IconsViewHolder holder, int position) {
        holder.image.setImageResource(iconList.get(position));
        holder.text.setText(titleList.get(position).toString());
    }
    @Override
    public int getItemCount() {
        return titleList.size();
    }
    public class IconsViewHolder extends RecyclerView.ViewHolder{
        protected ImageView image;
        protected TextView text;
        public IconsViewHolder(@NonNull View itemView) {
            super(itemView);
            image= (ImageView) itemView.findViewById(R.id.iv_icon);
            text= (TextView) itemView.findViewById(R.id.tv_title);
            itemView.setOnClickListener(v -> {
                mCardLsitner.onClick(getAdapterPosition());
            });
        }
    }
    public void setOnCardListener(CardListener mCardLsitner) {
        this.mCardLsitner = mCardLsitner;
    }

}
