package edu.uob;

import java.io.IOException;
import java.util.ArrayList;

public class ConditionParser {
    static String[] comparators = {"==", ">=", "<=", "!=",  ">", "<", "like"};
    int openBrackets;
    int closeBrackets;
    ArrayList<Integer> attributeIndexes;
    ArrayList<Integer> valueIndexes;


    public ConditionParser(){
        openBrackets = 0;
        closeBrackets = 0;
        attributeIndexes = new ArrayList<Integer>();
        valueIndexes = new ArrayList<Integer>();
    }

    public boolean parseCondition(ArrayList<String> tokens, int index) throws IOException {
        if (tokens.get(index).equals("(")){
            openBrackets++;
            return openBracket(tokens, index);
        }
        else {
            attributeIndexes.add(index);
            return attributeName(tokens, index);
        }
    }

    public boolean openBracket(ArrayList<String> tokens, int index) throws IOException {
        if (tokens.get(index+1).equals("(")){
            openBrackets++;
            return openBracket(tokens, index+1);
        }
        else {
            attributeIndexes.add(index+1);
            return attributeName(tokens, index+1);
        }
    }

    public boolean closedBracket(ArrayList<String> tokens, int index) throws IOException {
        if (tokens.get(index+1).equals(";")){
            if (closeBrackets == openBrackets && attributeIndexes.size() == valueIndexes.size()) return true;
            else return false;
        }
        else if (tokens.get(index+1).toLowerCase().equals("and") || tokens.get(index+1).toLowerCase().equals("or")){
            return boolOperator(tokens, index+1);
        }
        else return false;
    }

    public boolean attributeName(ArrayList<String> tokens, int index) throws IOException {
        if (containsComparator(tokens.get(index))){
            ArrayList<String> splitArray = comparatorSplit(tokens.get(index));
            if (splitArray.size() == 2) return valueCheck(tokens, index+1);
            else if (splitArray.size() == 3){
                if (tokens.get(index+1).equals(";")) {
                    valueIndexes.add(index);
                    if (closeBrackets == openBrackets && attributeIndexes.size() == valueIndexes.size()) return true;
                    else return false;
                }
                else if (tokens.get(index+1).equals("or") || tokens.get(index+1).equals("and")){
                    return boolOperator(tokens, index+1);
                }
                else if (tokens.get(index+1).equals(")")) return closedBracket(tokens, index+1);
                else if (containsComparator(tokens.get(index+1)) && !isSingleQuoted(tokens.get(index+1))) return false;
            }
        }
        else if (isComparator(tokens.get(index+1))) return valueCheck(tokens, index+2);
        else if (containsComparator(tokens.get(index+1)) && !isSingleQuoted(tokens.get(index))) {
            return valueCheck(tokens, index + 1);
        }
        return false;
    }

    public boolean valueCheck(ArrayList<String> tokens, int index) throws IOException {
        valueIndexes.add(index+1);
        if (containsComparator(tokens.get(index)) && !isSingleQuoted(tokens.get(index))){
            ArrayList<String> splitArray = comparatorSplit(tokens.get(index));
            if (!isComparator(splitArray.get(1)) || splitArray.get(2) == null) return false;
            if (!validValue(splitArray.get(2))) return false;
        }
        else if (!validValue(tokens.get(index))) return false;
        if (tokens.get(index+1).equals(";")){
            if (closeBrackets == openBrackets && attributeIndexes.size() == valueIndexes.size()) return true;
            else return false;
        }
        else if (tokens.get(index+1).equals(")")){
            closeBrackets++;
            return closedBracket(tokens, index+1);
        }
        else if (tokens.get(index+1).toLowerCase().equals("and") || tokens.get(index+1).toLowerCase().equals("or")){
            return boolOperator(tokens, index+1);
        }
        return false;
    }

    public boolean boolOperator(ArrayList<String> tokens, int index) throws IOException {
        if  (tokens.get(index+1).equals("(")){
            openBrackets++;
            return openBracket(tokens, index+1);
        }
        else {
            attributeIndexes.add(index+1);
            return attributeName(tokens, index + 1);
        }
    }

    static public boolean containsComparator(String token){
        for (int i = 0; i < comparators.length; i++){
            if (token.contains(comparators[i])) return true;
        }
        return false;
    }

    static public ArrayList<String> comparatorSplit(String token){
        for (String comparator : comparators) {
            if (token.contains(comparator)) {
                ArrayList<String> splitString = new ArrayList<String>();
                String[] tempSplit = token.split(comparator);
                splitString.add(tempSplit[0]);
                splitString.add(comparator);
                if (tempSplit.length == 2) splitString.add(tempSplit[1]);
                return splitString;
            }
        }
        return null;
    }

    public boolean isComparator(String input){
        for (String comparator : comparators){
            if (comparator.equals(input)){
                return true;
            }
        }
        return false;
    }

    public ArrayList<Integer> getAttributeIndexes(){
        return attributeIndexes;
    }

    public static boolean isSingleQuoted(String token){
        return token.charAt(0) == '\'' && token.charAt(token.length() - 1) == '\'';
    }

    public boolean validValue(String value){
        try {Integer.parseInt(value);
            return true;
        } catch (Exception e){
            try{Float.parseFloat(value);
                return true;
            } catch(Exception ex){
                if (value.toLowerCase().equals("false") || value.toLowerCase().equals("true")){
                    return true;
                }
                if (isSingleQuoted(value)){
                    return true;
                }
            }
        }
        return false;
    }
}
