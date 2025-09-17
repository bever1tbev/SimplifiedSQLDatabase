package edu.uob;

import java.io.*;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;

public class Table{
    File file;
    String name;
    String parent;
    ArrayList<String> attributes;
    ArrayList<ArrayList<String>> entries;
    FileWriter writer;
    FileReader reader;
    BufferedReader buffReader;
    BufferedWriter buffWriter;
    Integer currentId;

    public Table(String tableName, File tableLocation, String parentName) {
        name = tableName;
        parent = parentName;
        file = tableLocation;
        currentId = 1;
        entries = new ArrayList<ArrayList<String>>();
        attributes = new ArrayList<String>();
    }


    public void addAttributes(ArrayList<String> tokens) throws IOException {
        writer = new FileWriter(file, true);
        buffWriter = new BufferedWriter(writer);
        attributes.add("id");
        buffWriter.write("id\t");
        for ( int i = 4; i < tokens.size()-2; i++){
            if (tokens.get(i).equals(",")) buffWriter.write("\t");
            else {
                attributes.add(tokens.get(i).toLowerCase());
                buffWriter.write(tokens.get(i));
            }
        }
        buffWriter.newLine();
        buffWriter.close();
    }

    public void insert(ArrayList<String> tokens) throws IOException {
        writer = new FileWriter(file, true);
        buffWriter = new BufferedWriter(writer);
        buffWriter.write(Integer.toString(currentId) + "\t");
        for (int i=5; i<tokens.size()-2; i++){
            if (tokens.get(i).equals(",")) buffWriter.write("\t");
            else if (ConditionParser.isSingleQuoted(tokens.get(i))) buffWriter.write(tokens.get(i).split("\'")[1]);
            else buffWriter.write(tokens.get(i));
        }
        ++currentId;
        buffWriter.newLine();
        buffWriter.close();
    }

    public void alter(ArrayList<String> tokens) throws IOException {
        ArrayList<ArrayList<String>> fileContent = fileToArray();
        if (tokens.get(3).equals("drop")){
            int indexHold = fileContent.get(0).indexOf(tokens.get(4));
            attributes.remove(tokens.get(4).toLowerCase());
            for (ArrayList<String> strings : fileContent) {
                strings.remove(indexHold);
            }
        }
        else if (tokens.get(3).equals("add")){
            attributes.add(tokens.get(4).toLowerCase());
            fileContent.get(0).add(tokens.get(4));
            for (int i=1; i < fileContent.size(); i++){
                fileContent.get(i).add(" ");
            }
        }
        arrayToFile(fileContent);
    }

    public void deleteEntry(ArrayList<String> entry) throws IOException {
        ArrayList<ArrayList<String>> tempArray = fileToArray();
        if (tempArray.remove(entry)){
            arrayToFile(tempArray);
        }
    }

    public void updateEntry(ArrayList<String> metEntry, int index, String newValue) throws IOException {
        ArrayList<ArrayList<String>> tempArray = fileToArray();
        tempArray.get(tempArray.indexOf(metEntry)).set(index, newValue);
        arrayToFile(tempArray);
    }

    public ArrayList<ArrayList<String>> fileToArray() throws IOException{
        String lineHold;
        ArrayList<ArrayList<String>> sortedFile = new ArrayList<ArrayList<String>>();
        reader = new FileReader(file);
        buffReader = new BufferedReader(reader);
        do {
            ArrayList<String> tempArray = new ArrayList<String>();
            lineHold = buffReader.readLine();
            try{tempArray.addAll(Arrays.asList(lineHold.split("\t")));}
            catch(Exception e){break;}
            sortedFile.add(tempArray);
        } while (!lineHold.equals(null));
        buffReader.close();
        return sortedFile;
    }

    public boolean arrayToFile(ArrayList<ArrayList<String>> newFileContent) throws IOException{
        if (!file.delete()) return false;
        if (!file.createNewFile()) return false;
        writer = new FileWriter(file, false);
        buffWriter = new BufferedWriter(writer);
        for (int i = 0; i < newFileContent.size(); ++i) {
            String tempString = "";
            for (int  j = 0; j < newFileContent.get(i).size(); ++j) {
                tempString = tempString.concat(newFileContent.get(i).get(j));
                if (j != newFileContent.get(i).size() - 1) tempString = tempString.concat("\t");
                else tempString = tempString.concat("\n");
            }
            buffWriter.write(tempString);
        }
        buffWriter.close();
        return true;
    }

    public ArrayList<String> getAttributes() {
        return attributes;
    }

    public void setAttributes(ArrayList<String> input) {
        attributes = input;
    }

}
