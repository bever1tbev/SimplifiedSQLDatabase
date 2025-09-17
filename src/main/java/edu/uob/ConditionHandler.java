package edu.uob;

import java.io.IOException;
import java.util.ArrayList;

public class ConditionHandler {
    ArrayList<ArrayList<String>> metEntries;
    ArrayList<ArrayList<String>> entries;
    boolean noAsterisk;
    boolean noCond;
    public ConditionHandler(){
        noCond = false;
        noAsterisk = false;
    }

    public boolean checkExistance(DBServer server, String tableName) throws IOException {
        Table table = server.findUsed().findTable(tableName);
        ArrayList<String> splitArray;
        for(int i = 0; i < server.condParse.getAttributeIndexes().size(); i++){
            if (table.getAttributes().contains(server.getToken(server.condParse.getAttributeIndexes().get(i)))) {
                return true;
            }
            if (ConditionParser.containsComparator(server.getToken(server.condParse.getAttributeIndexes().get(i)))) {
                splitArray = ConditionParser.comparatorSplit(server.getToken(server.condParse.getAttributeIndexes().get(i)));
                if (table.getAttributes().contains(splitArray.get(0))) return true;
            }
        }
        return false;
    }

    public void nonAsterisk(ArrayList<String> tokens, ArrayList<String> attributes){
        ArrayList<ArrayList<String>> tempArray = new ArrayList<ArrayList<String>>();
        ArrayList<Integer> attributeIndexes = new ArrayList<Integer>();
        ArrayList<String> tempRow = new ArrayList<String>();
        noAsterisk = true;
        for (int i = 1; i < tokens.indexOf("from"); i++){
            if (!tokens.get(i).equals(",")) {
                attributeIndexes.add(attributes.indexOf(tokens.get(i)));
            }
        }
        for  (int i = 0; i < attributeIndexes.size(); i++){
            tempRow.add(attributes.get(attributeIndexes.get(i)));
        }
        tempArray.add(tempRow);
        for (int j = 0; j < metEntries.size(); j++) {
            tempRow = new ArrayList<String>();
            for (int i = 0; i < attributeIndexes.size(); i++) {
                tempRow.add(metEntries.get(j).get(attributeIndexes.get(i)));
            }
            tempArray.add(tempRow);
        }
        metEntries = tempArray;
    }

    public String printMetEntries(){
        String output = new String();
        if (!noAsterisk && !noCond){
            for (int i = 0; i < entries.get(0).size(); i++){
                output = output.concat(entries.get(0).get(i) + "\t");
            }
        }
        output = output.concat("\n");
        for (int i = 0; i < metEntries.size(); i++){
            for  (int j = 0; j < metEntries.get(i).size(); j++){
                output = output.concat(metEntries.get(i).get(j) + "\t");
            }
            output = output.concat("\n");
        }
        return output;
    }
    
    public void noCondition(){
        noCond = true;
        metEntries = entries;
    }

    public void findMetEntries(ArrayList<String> tokens, int index){
        if (tokens.get(index).equals("(")){
            metEntries = openBracket(tokens, index, new SQLCondition()).getMetEntries();
        }
        else if (ConditionParser.containsComparator(tokens.get(index))){
            ArrayList<String> splitArray = ConditionParser.comparatorSplit(tokens.get(index));
            SQLCondition initialInput = new SQLCondition();
            Integer adjust = 1;
            if (splitArray.size() == 2){
                initialInput.addContents(splitArray.get(0), splitArray.get(1), tokens.get(index+1));
                ++adjust;
            }
            else if (splitArray.size() == 3){
                initialInput.addContents(splitArray.get(0), splitArray.get(1), splitArray.get(2));
            }
            initialInput.findMetEntries(entries);
            if (tokens.get(index+adjust).equals(")")){
                metEntries = closeBracket(tokens, index+adjust, initialInput).getMetEntries();
            }
            else if (tokens.get(index+adjust).equals("and") || tokens.get(index+adjust).equals("or")){
                metEntries = andOr(tokens, index+adjust, initialInput).getMetEntries();
            }
            else if (tokens.get(index+adjust).equals(";")){
                metEntries = initialInput.getMetEntries();
            }
        }
        else{
            metEntries = compEval(tokens, index+1, new SQLCondition()).getMetEntries();
        }
    }

    public SQLCondition openBracket(ArrayList<String> tokens, int index, SQLCondition inputCond){
        if (tokens.get(index+1).equals("(")){
            return openBracket(tokens, index+1, inputCond);
        }
        else {
            return compEval(tokens, index+2, inputCond);
        }
    }

    public SQLCondition compEval(ArrayList<String> tokens, int index, SQLCondition inputCond) {
        Integer adjust = 1;
        if (tokens.get(index+1).equals(")")
                || tokens.get(index+1).equals(";")
                || tokens.get(index+1).equals("and") || tokens.get(index+1).equals("or")){
            ArrayList<String> splitArray = ConditionParser.comparatorSplit(tokens.get(index));
            inputCond.addContents(tokens.get(index-1), splitArray.get(1), splitArray.get(2));
        }
        else {
            inputCond.addContents(tokens.get(index - 1), tokens.get(index), tokens.get(index + 1));
            ++adjust;
        }
        inputCond.findMetEntries(entries);
        if (tokens.get(index+adjust).equals(")")) {
            return closeBracket(tokens, index+adjust, inputCond);
        }
        else if (tokens.get(index+adjust).equals("and") || tokens.get(index+adjust).equals("or")){
            return andOr(tokens, index+adjust, inputCond);
        }
        return inputCond;
    }

    public SQLCondition andOr(ArrayList<String> tokens, int index, SQLCondition inputCond){
        SQLCondition newCond;
        if (tokens.get(index+1).equals("(")){
            newCond = openBracket(tokens, index+1, new SQLCondition());
        }
        else {
            newCond = compEval(tokens, index+2, new SQLCondition());
        }
        return andOrAct(inputCond, newCond, tokens.get(index));
    }

    public SQLCondition closeBracket(ArrayList<String> tokens, int index, SQLCondition inputCond){
        if (tokens.get(index+1).equals(")")){
            return closeBracket(tokens, index+1, inputCond);
        }
        else if (tokens.get(index+1).equals("and") || tokens.get(index+1).equals("or")){
            return andOr(tokens, index+1, inputCond);
        }
        else {
            return inputCond;
        }
    }

    public SQLCondition andOrAct(SQLCondition condition1, SQLCondition condition2, String logic){
        SQLCondition output = new SQLCondition();
        for (int i = 0; i < condition1.metEntries.size(); i++){
            for (int j = 0; j < condition2.metEntries.size(); j++){
                if ((condition1.metEntries.get(i).equals(condition2.metEntries.get(j))
                        && logic.equals("and"))
                        || (!condition1.metEntries.get(i).equals(condition2.metEntries.get(j))
                        && logic.equals("or"))){
                    output.getMetEntries().add(condition2.metEntries.get(i));
                }
            }
        }
        return output;
    }

    public void addTable(Table table) throws IOException {
        entries = table.fileToArray();
        table.entries = entries;
    }

    public ArrayList<ArrayList<String>> getMetEntries(){
        return metEntries;
    }


}
