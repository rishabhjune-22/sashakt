package com.sparkleserv.sargujapolice.Adapter;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.sparkleserv.sargujapolice.Listners.CardListener;
import com.sparkleserv.sargujapolice.Models.Contact;
import com.sparkleserv.sargujapolice.R;

import java.util.List;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactsVH> implements Filterable {
    private Context mContext;
    private List<Contact> mContactList;
    private CardListener mListner;
    private CardView mCardView;

    public ContactsAdapter(Context mContext, List<Contact> mContactList) {
        this.mContext = mContext;
        this.mContactList = mContactList;
    }

    public void UpdateResult(List<Contact> mContactList) {
        this.mContactList = mContactList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactsVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_contact_view, parent, false);
        return new ContactsVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactsVH holder, int position) {
        Contact contact = mContactList.get(position);
        if (contact != null) {
            holder.tvName.setText("" + contact.getName());
            holder.tvContact.setPaintFlags(View.INVISIBLE);
            if (contact.getDesignation_name_hindi() != null) {
                holder.tvPost.setText("" + contact.getDesignation_name_hindi());
            } else {
                holder.tvPost.setText("");
            }
            if (contact.getCont_personal_no() != null) {
                holder.tvContact.setText("" + contact.getCont_personal_no());
            } else {
                holder.tvContact.setText("");
            }
        }
    }

    @Override
    public int getItemCount() {
        return mContactList.size();
    }

    @Override
    public Filter getFilter() {
        return null;
    }

    public class ContactsVH extends RecyclerView.ViewHolder {
        TextView tvName, tvContact, tvPost;

        public ContactsVH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPost = itemView.findViewById(R.id.tv_post);
            tvContact = itemView.findViewById(R.id.tv_contact);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (mListner != null)
                        mListner.onClick(getAdapterPosition());
                }
            });
            tvContact.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + tvContact.getText().toString().trim()));
                    mContext.startActivity(intent);
                }
            });
        }
    }

    public void setOnCardListner(CardListener mListner) {
        this.mListner = mListner;
    }

}
