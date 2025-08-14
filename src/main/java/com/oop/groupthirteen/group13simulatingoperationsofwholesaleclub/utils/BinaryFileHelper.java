package com.oop.groupthirteen.group13simulatingoperationsofwholesaleclub.utils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BinaryFileHelper {

    /**
     * Save a single object to file (appends to existing file).
     */
    public static void saveObject(File file, Object obj) {
        try {
            createDirIfNotExists(file);
            boolean append = file.exists();

            FileOutputStream fos = new FileOutputStream(file, append);
            ObjectOutputStream oos = append
                    ? new AppendableObjectOutputStream(fos)
                    : new ObjectOutputStream(fos);

            oos.writeObject(obj);
            oos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Read all objects from a binary file into a list.
     */
    public static <T> List<T> readAllObjects(File file) {
        List<T> objects = new ArrayList<>();

        if (!file.exists()) return objects;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            while (true) {
                try {
                    @SuppressWarnings("unchecked")
                    T obj = (T) ois.readObject();
                    objects.add(obj);
                } catch (EOFException eof) {
                    break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }

        return objects;
    }

    /**
     * Overwrite file with the full list of objects.
     */
    public static <T> void writeAllObjects(File file, List<T> objects) {
        try {
            createDirIfNotExists(file);

            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            for (T obj : objects) {
                oos.writeObject(obj);
            }
            oos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Create parent directory if it doesn't exist.
     */
    private static void createDirIfNotExists(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    /**
     * Helper to prevent header corruption when appending objects.
     */
    private static class AppendableObjectOutputStream extends ObjectOutputStream {
        public AppendableObjectOutputStream(OutputStream out) throws IOException {
            super(out);
        }

        @Override
        protected void writeStreamHeader() throws IOException {
            // Don’t write a new header when appending
        }
    }
}
