package ru.heroforms;

public enum Form {
    NONE("Обычный", "Вернуть свой скин", 0xFF888888),
    AVREL("Аврель", "R: полёт", 0xFF5FD8C0),
    NIKITA("Никита", "Пузо, сила IV, сопр. I, медл. I", 0xFFE8A33D),
    LIRA("Лира", "R: причёска и волны урона", 0xFFE56B9F),
    NOVA("Нова", "Вторая форма Лиры", 0xFF9B6BFF);

    public final String title, info;
    public final int color;
    Form(String title, String info, int color) { this.title = title; this.info = info; this.color = color; }
    public static Form byId(int i) { return i >= 0 && i < values().length ? values()[i] : NONE; }
}
