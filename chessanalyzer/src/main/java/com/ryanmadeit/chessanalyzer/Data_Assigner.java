package com.ryanmadeit.chessanalyzer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Data_Assigner{

String OutputString="";
Pattern pattern;
Matcher matcher;
String whiteMoves="";
String blackMoves="";
String botFilter="";

    public String filter_Data(String data){

        //find link:
        pattern = Pattern.compile("\\[Link \"(.*?)\"\\]",Pattern.CASE_INSENSITIVE);
        matcher = pattern.matcher(data);
        if (matcher.find()) {
            OutputString = "Match Link"+matcher.group(1); // capture inside quotes
        }
        //find players White
        pattern = Pattern.compile("\\[White \"(.*?)\"\\]",Pattern.CASE_INSENSITIVE);
        matcher = pattern.matcher(data);
        if (matcher.find()) {
            OutputString += "\n"+"Playing White:"+matcher.group(1); // capture inside quotes
        }
        //find player Black
        pattern = Pattern.compile("\\[Black \"(.*?)\"\\]",Pattern.CASE_INSENSITIVE);
        matcher = pattern.matcher(data);
        if(matcher.find()){
            OutputString += "\n"+"Playing Black:"+matcher.group(1);
        }
        //get the analysis:
        pattern = Pattern.compile(("([0-9]+\\.\\.\\.\\s*[a-hKQRNB][a-h1-8x+#=]*|[0-9]+\\.\\s*[a-hKQRNB][a-h1-8x+#=]*)"));
        matcher = pattern.matcher(data);
        while(matcher.find()){
            String moves = matcher.group(1).trim();
            if(moves.contains("...")){
                moves=moves.replace("...", ".");
                blackMoves+=moves+" ";
            }
            else{
                whiteMoves+=moves+" ";
            }
            
        }
        OutputString += "\nWhite Moves: " + whiteMoves.trim();
        OutputString += "\nBlack Moves: " + blackMoves.trim();

        return OutputString;
    }
    public String bot_Filter(){

        botFilter = "White Moves: " + whiteMoves.trim() + "\nBlack Moves: " + blackMoves.trim();

        return botFilter;
    }
}