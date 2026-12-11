package oy.tol.tira.books;

public class WordCount implements Comparable<WordCount> {

   private String word;
   private int count;
   private int order;

   public WordCount(String word, int count, int order) {
      this.word = word;
      this.count = count;
      this.order = order;
   }

   public String getWord() {
      return word;
   }

   public int getCount() {
      return count;
   }

   @Override
   public int compareTo(WordCount other) {
      if (count != other.count) {
         return other.count - count;
      }
      return order - other.order;
   }
}
