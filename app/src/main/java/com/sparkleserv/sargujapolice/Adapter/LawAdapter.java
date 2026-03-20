package com.sparkleserv.sargujapolice.Adapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.sparkleserv.sargujapolice.Listners.CardActionListener;
import com.sparkleserv.sargujapolice.Models.News;
import com.sparkleserv.sargujapolice.R;
import java.util.List;


public class LawAdapter extends RecyclerView.Adapter<LawAdapter.EntryInfoVH> {
    private Context mContext;
    private List<News> mEntryList;
    private CardActionListener mListener;
    public LawAdapter(Context mContext, List<News> mEntryList) {
        this.mContext = mContext;
        this.mEntryList = mEntryList;
    }

    public void updateResult(List<News> mEntryList) {
        this.mEntryList = mEntryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryInfoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_law, parent, false);
        return new EntryInfoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryInfoVH infoVH, int position) {
        News EntryInfo = mEntryList.get(position);
        if (EntryInfo != null){
            infoVH.mTitle.setText(""+EntryInfo.getNews_title());
        }
    }

    @Override
    public int getItemCount() {
        if(mEntryList!=null && !mEntryList.isEmpty()  && mEntryList.size()>0) {
            return mEntryList.size();
        }else{
            return 0;
        }
    }

    public class EntryInfoVH extends RecyclerView.ViewHolder {
        TextView mTitle;
        public EntryInfoVH(@NonNull View itemView) {
            super(itemView);
            mTitle = itemView.findViewById(R.id.tvTitle);
            itemView.setOnClickListener(v -> {
                mListener.onClick(getAdapterPosition());
            });
        }
    }//end
    public void setOnCardListener(CardActionListener mListener) {
        this.mListener = mListener;
    }
}
