package oy.tol.tira.books;

public final class BookFactory {
    private BookFactory() {
    }

    public static Book createBook() {
        return new HashTableBook();
    }
}
