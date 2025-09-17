package edu.uob;

import java.io.IOException;
import java.util.ArrayList;

public class Parser {
    String[] keywords = {"use", "create", "database", "table", "drop"
            , "alter", "insert", "into", "values", "select", "from"
            , "where", "update", "set", "delete", "join", "and"
            , "on", "add", "or", "like"};
    String[] symbols = {"¬", "|","\'", "\"", "£", "!" , "#" , "$" , "%" , "&" , "(" , ")" , "*" , "+" , "," , "-"
            ,"." , "/", ":" , ";" , ">" , "=" , "<" , "?" , "@" , "[" , "\\" , "]" , "^" , "_" , "`" , "{" , "}" , "~"};

    public Parser(){
    }

    public boolean parseUse(ArrayList<String> tokens){
        if (tokens.size() != 3) return false;
        else return true;
    }

    public boolean parseCreate(ArrayList<String> tokens){
        if (!tokens.get(1).equals("table") && !tokens.get(1).equals("database")) return false;
        if (tokens.size() < 4) return false;
        if (tokens.size() > 4 && !tokens.get(1).equals("table")) return false;
        if (tokens.size() > 4) {
            if (!tokens.get(3).equals("(") || !tokens.get(tokens.size()-2).equals(")")) {
                return false;
            }
            for (int i = 4; i < tokens.size()-2; i++) {
                 if (i % 2 == 0 && tokens.get(i).equals(",")
                         || i % 2 != 0 && !tokens.get(i).equals(",")
                         || i == tokens.size()-3 && tokens.get(i).equals(",")) {
                     return false;
                 }
            }
        }
        return true;
    }

    public boolean parseInsert (ArrayList<String> tokens){
        if (!tokens.get(1).equals("into") || !tokens.get(3).equals("values") || !tokens.get(4).equals("(")
                || !tokens.get(tokens.size()-2).equals(")")
                || tokens.get(tokens.size()-3).equals(",")
                || tokens.size() < 8) {
            return false;
        }
        for (int i = 5; i < tokens.size()-2; i++) {
            if (i % 2 != 0 && tokens.get(i).equals(",")
                    || i % 2 == 0 && !tokens.get(i).equals(",")
                    || i == tokens.size()-3 && tokens.get(i).equals(",")) {
                return false;
            }
        }
        return true;
    }

    public boolean parseDrop (ArrayList<String> tokens){
        if (tokens.size() != 4 || (tokens.get(1).equals("database") && tokens.get(1).equals("table"))){
            return false;
        }
        return true;
    }

    public boolean parseAlter (ArrayList<String> tokens){
        if (!tokens.get(1).equals("table") || tokens.size() != 6
                || (!tokens.get(3).equals("drop") && !tokens.get(3).equals("add"))){
            return false;
        }
        return true;
    }

    public boolean parseJoin (ArrayList<String> tokens){
        if (tokens.size() != 9 || !tokens.get(2).equals("and")
                || !tokens.get(4).equals("on") || !tokens.get(6).equals("and")){
            return false;
        }
        return true;
    }

    public boolean parseDelete (ArrayList<String> tokens) throws IOException {
        if (!tokens.get(1).equals("from") || !tokens.get(3).equals("where") || tokens.size() < 6) return false;
        return true;
    }

    public boolean parseUpdate (ArrayList<String> tokens) throws IOException {
        if (!tokens.get(2).equals("set")) return false;
        if (!tokens.contains("where")) return false;
        if (tokens.get(tokens.indexOf("where")-1).equals(",")) return false;
        for  (int i = 3; i < tokens.indexOf("where"); i++) {
            switch(i % 4){
                case 0: if (!tokens.get(i).equals("=")) return false;
                    else break;
                case 2: if (!tokens.get(i).equals(",")) return false;
                else break;
                default: break;
            }
        }
        return true;
    }

    public boolean parseSelect (ArrayList<String> tokens) throws IOException {
        if (tokens.size() < 5) return false;
        if (tokens.get(1).equals("*")){
            if  (!tokens.get(2).equals("from")
                    || (!tokens.get(4).equals("where") && tokens.size() > 5)) {
                return false;
            }
        }
        else{
            if (!tokens.contains("from")
                    || tokens.get(tokens.indexOf("from")-1).equals(",")
                    || !tokens.get(tokens.indexOf("from")+2).equals("where")) {
                return false;
            }
            else {
                for (int i = 1; i < tokens.indexOf("from"); i++) {
                    if ((i % 2 == 0 && !tokens.get(i).equals(","))
                            || (i % 2 != 0 && tokens.get(i).equals(","))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean validName(String token){
        for (String s : keywords){
            if (s.equals(token)) return false;
        }
        for (String s : symbols){
            if (token.contains(s)) return false;
        }
        return true;
    }
}
