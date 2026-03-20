package com.sparkleserv.sargujapolice.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.sparkleserv.sargujapolice.R;
public class CategoryListAdapter extends ArrayAdapter<String> {

    private final Activity context;
    private final String[] mTitle;
    private final Integer[] mImage;

    public CategoryListAdapter(Activity context, String[] mTitle, Integer[] mImage) {
        super(context, R.layout.category_list, mTitle);
        this.context = context;
        this.mTitle = mTitle;
        this.mImage = mImage;
    }

    public View getView(int position, View view, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View rowView = inflater.inflate(R.layout.category_list, null, true);
        CardView cardView = (CardView) rowView.findViewById(R.id.cv_card);
        TextView tvTitle = (TextView) rowView.findViewById(R.id.tv_title);
        ImageView ivIcon = (ImageView) rowView.findViewById(R.id.iv_icon);
        tvTitle.setText(mTitle[position]);
        ivIcon.setImageResource(mImage[position]);
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AppCompatActivity activity = (AppCompatActivity) view.getContext();
//                Intent intent = new Intent(activity, SubDirActivity.class);
//                intent.putExtra("position", position);
//                activity.startActivity(intent);
            }
        });
        return rowView;
    }
}
