package oy.tol.tira.books;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class HashTableBook implements Book {

   private static final int DEFAULT_CAPACITY = 1024;
   private static final double LOAD_FACTOR = 0.5;
   private static final int MAX_WORD_LENGTH = 100;
   private static final int TOP_LIST_SIZE = 100;

   private String bookFile = null;
   private String wordsToIgnoreFile = null;
   private WordFilter filter = null;
   private String[] words = null;
   private int[] counts = null;
   private int[] orders = null;
   private WordCount[] topList = null;
   private int uniqueWordCount = 0;
   private int totalWordCount = 0;
   private int ignoredWordsTotal = 0;
   private int collisionCount = 0;
   private int maxProbingSteps = 0;
   private int reallocationCount = 0;

   @Override
   public void setSource(String fileName, String ignoreWordsFile) throws FileNotFoundException {
      if (!checkFile(fileName) || !checkFile(ignoreWordsFile)) {
         throw new FileNotFoundException("Cannot find the specified files");
      }
      bookFile = fileName;
      wordsToIgnoreFile = ignoreWordsFile;
   }

   @Override
   public void countUniqueWords() throws IOException, OutOfMemoryError {
      if (bookFile == null || wordsToIgnoreFile == null) {
         throw new IOException("No file(s) specified");
      }
      words = new String[DEFAULT_CAPACITY];
      counts = new int[DEFAULT_CAPACITY];
      orders = new int[DEFAULT_CAPACITY];
      uniqueWordCount = 0;
      totalWordCount = 0;
      ignoredWordsTotal = 0;
      collisionCount = 0;
      maxProbingSteps = 0;
      reallocationCount = 0;
      filter = new WordFilter();
      filter.readFile(wordsToIgnoreFile);
      BufferedReader reader = new BufferedReader(new FileReader(bookFile, StandardCharsets.UTF_8));
      int[] letters = new int[MAX_WORD_LENGTH];
      int length = 0;
      int character;
      while ((character = reader.read()) != -1) {
         if (Character.isLetter(character)) {
            if (length < MAX_WORD_LENGTH) {
               letters[length] = character;
               length++;
            }
         } else if (length > 0) {
            handleWord(new String(letters, 0, length).toLowerCase(Locale.ROOT));
            length = 0;
         }
      }
      if (length > 0) {
         handleWord(new String(letters, 0, length).toLowerCase(Locale.ROOT));
      }
      reader.close();
      createTopList();
   }

   private void handleWord(String word) {
      if (word.length() < 2 || filter.shouldFilter(word)) {
         ignoredWordsTotal++;
         return;
      }
      totalWordCount++;
      if ((uniqueWordCount + 1) > words.length * LOAD_FACTOR) {
         reallocate();
      }
      int index = Math.floorMod(hash(word), words.length);
      int steps = 0;
      while (words[index] != null) {
         if (words[index].equals(word)) {
            counts[index]++;
            return;
         }
         if (steps == 0) {
            collisionCount++;
         }
         steps++;
         index = (index + 1) % words.length;
      }
      if (steps > maxProbingSteps) {
         maxProbingSteps = steps;
      }
      words[index] = word;
      counts[index] = 1;
      orders[index] = uniqueWordCount;
      uniqueWordCount++;
   }

   private int hash(String word) {
      int hash = 5381;
      for (int index = 0; index < word.length(); index++) {
         hash = hash * 33 + word.charAt(index);
      }
      return hash;
   }

   private void reallocate() {
      String[] oldWords = words;
      int[] oldCounts = counts;
      int[] oldOrders = orders;
      words = new String[oldWords.length * 2];
      counts = new int[oldWords.length * 2];
      orders = new int[oldWords.length * 2];
      reallocationCount++;
      for (int oldIndex = 0; oldIndex < oldWords.length; oldIndex++) {
         if (oldWords[oldIndex] != null) {
            int index = Math.floorMod(hash(oldWords[oldIndex]), words.length);
            while (words[index] != null) {
               index = (index + 1) % words.length;
            }
            words[index] = oldWords[oldIndex];
            counts[index] = oldCounts[oldIndex];
            orders[index] = oldOrders[oldIndex];
         }
      }
   }

   private void createTopList() {
      WordCount[] all = new WordCount[uniqueWordCount];
      int next = 0;
      for (int index = 0; index < words.length; index++) {
         if (words[index] != null) {
            all[next] = new WordCount(words[index], counts[index], orders[index]);
            next++;
         }
      }
      Algorithms.fastSort(all);
      int size = uniqueWordCount < TOP_LIST_SIZE ? uniqueWordCount : TOP_LIST_SIZE;
      topList = new WordCount[size];
      for (int index = 0; index < size; index++) {
         topList[index] = all[index];
      }
   }

   @Override
   public void report() {
      if (topList == null) {
         System.out.println("*** No words to report! ***");
         return;
      }
      System.out.println("Listing words from a file: " + bookFile);
      System.out.println("Ignoring words from a file: " + wordsToIgnoreFile);
      for (int index = 0; index < topList.length; index++) {
         String word = String.format("%-20s", topList[index].getWord()).replace(' ', '.');
         System.out.format("%4d. %s %6d%n", index + 1, word, topList[index].getCount());
      }
      System.out.println("Count of words in total: " + totalWordCount);
      System.out.println("Count of unique words: " + uniqueWordCount);
      System.out.println("Count of words to ignore: " + filter.ignoreWordCount());
      System.out.println("Ignored words count: " + ignoredWordsTotal);
      System.out.println("Hash table capacity: " + words.length);
      System.out.println("Hash table collisions: " + collisionCount);
      System.out.println("Longest probing: " + maxProbingSteps);
      System.out.println("Hash table reallocations: " + reallocationCount);
   }

   @Override
   public void close() {
      bookFile = null;
      wordsToIgnoreFile = null;
      words = null;
      counts = null;
      orders = null;
      topList = null;
      if (filter != null) {
         filter.close();
      }
      filter = null;
   }

   @Override
   public int getUniqueWordCount() {
      return uniqueWordCount;
   }

   @Override
   public int getTotalWordCount() {
      return totalWordCount;
   }

   @Override
   public String getWordInListAt(int position) {
      if (topList != null && position >= 0 && position < topList.length) {
         return topList[position].getWord();
      }
      return null;
   }

   @Override
   public int getWordCountInListAt(int position) {
      if (topList != null && position >= 0 && position < topList.length) {
         return topList[position].getCount();
      }
      return -1;
   }

   private boolean checkFile(String fileName) {
      if (fileName == null) {
         return false;
      }
      File file = new File(fileName);
      return file.exists() && !file.isDirectory();
   }
}
