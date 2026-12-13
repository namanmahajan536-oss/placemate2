package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Safe line-based console input. Password prompts hide typed characters when the terminal supports it. */
public class InputHelper {
    private final Scanner scanner=new Scanner(System.in);
    private final java.io.Console console=System.console();
    public String readString(String prompt){if(console!=null){String value=console.readLine("%s",prompt);return value==null?"":value.trim();}System.out.print(prompt);return scanner.nextLine().trim();}
    public String readPassword(String prompt){
        try { if(console!=null){char[] chars=console.readPassword("%s",prompt);return chars==null?"":new String(chars);} }
        catch(RuntimeException ignored) { }
        // Redirected input is read without writing its value back to output.
        System.out.print(prompt);
        return scanner.nextLine();
    }
    public int readInt(String prompt,int min,int max){while(true){try{int n=Integer.parseInt(readString(prompt));if(n>=min&&n<=max)return n;}catch(NumberFormatException ignored){}System.out.println("Enter a whole number from "+min+" to "+max+".");}}
    public double readDouble(String prompt,double min,double max){while(true){try{double n=Double.parseDouble(readString(prompt));if(Double.isFinite(n)&&n>=min&&n<=max)return n;}catch(NumberFormatException ignored){}System.out.println("Enter a number from "+min+" to "+max+".");}}
    public List<String> readList(String prompt){String value=readString(prompt);List<String> list=new ArrayList<>();for(String item:value.split(","))if(!item.trim().isEmpty())list.add(item.trim());return list;}
    public boolean confirm(String prompt){return readString(prompt+" (y/n): ").equalsIgnoreCase("y");}
}
