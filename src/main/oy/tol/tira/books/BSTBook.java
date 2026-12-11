package oy.tol.tira.books;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class BSTBook implements Book {

   private static final int MAX_WORD_LENGTH = 100;
   private static final int TOP_LIST_SIZE = 100;

   private class Node {
      String word;
      int count;
      int order;
      Node left;
      Node right;

      Node(String word, int order) {
         this.word = word;
         this.count = 1;
         this.order = order;
      }
   }

   private String bookFile = null;
   private String wordsToIgnoreFile = null;
   private WordFilter filter = null;
   private Node root = null;
   private WordCount[] allWords = null;
   private int nextIndex = 0;
   private WordCount[] topList = null;
   private int uniqueWordCount = 0;
   private int totalWordCount = 0;
   private int ignoredWordsTotal = 0;
   private int maxDepth = 0;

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
      root = null;
      uniqueWordCount = 0;
      totalWordCount = 0;
      ignoredWordsTotal = 0;
      maxDepth = 0;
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
      if (root == null) {
         root = new Node(word, uniqueWordCount);
         uniqueWordCount++;
         maxDepth = 1;
         return;
      }
      Node current = root;
      int depth = 1;
      while (true) {
         int comparison = word.compareTo(current.word);
         if (comparison == 0) {
            current.count++;
            return;
         }
         depth++;
         if (comparison < 0) {
            if (current.left == null) {
               current.left = new Node(word, uniqueWordCount);
               break;
            }
            current = current.left;
         } else {
            if (current.right == null) {
               current.right = new Node(word, uniqueWordCount);
               break;
            }
            current = current.right;
         }
      }
      uniqueWordCount++;
      if (depth > maxDepth) {
         maxDepth = depth;
      }
   }

   private void createTopList() {
      allWords = new WordCount[uniqueWordCount];
      nextIndex = 0;
      collect(root);
      Algorithms.fastSort(allWords);
      int size = uniqueWordCount < TOP_LIST_SIZE ? uniqueWordCount : TOP_LIST_SIZE;
      topList = new WordCount[size];
      for (int index = 0; index < size; index++) {
         topList[index] = allWords[index];
      }
      allWords = null;
   }

   private void collect(Node node) {
      if (node == null) {
         return;
      }
      collect(node.left);
      allWords[nextIndex] = new WordCount(node.word, node.count, node.order);
      nextIndex++;
      collect(node.right);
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
      System.out.println("Tree max depth: " + maxDepth);
   }

   @Override
   public void close() {
      bookFile = null;
      wordsToIgnoreFile = null;
      root = null;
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
