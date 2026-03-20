package com.sparkleserv.sargujapolice.Listners;

public interface CardActionListener {
    void onAdd(int po);

    void onView(int po);

    void onClick(int po);

    void onDelete(int po);

    void onEdit(int po);
}
