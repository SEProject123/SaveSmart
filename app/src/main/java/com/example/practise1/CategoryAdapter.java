package com.example.practise1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class CategoryAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Category> categories;

    public CategoryAdapter(Context context, ArrayList<Category> categories) {
        this.context = context;
        this.categories = categories;
    }

    @Override
    public int getCount() { return categories.size(); }

    @Override
    public Object getItem(int position) { return categories.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.categories_list_item, parent, false);
        }
        ImageView icon = convertView.findViewById(R.id.categoryIcon);
        TextView title = convertView.findViewById(R.id.categoryTitle);

        Category c = categories.get(position);
        icon.setImageResource(c.getIcon());
        title.setText(c.getTitle());

        return convertView;
    }
}
