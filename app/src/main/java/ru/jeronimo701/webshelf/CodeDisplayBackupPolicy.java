package ru.jeronimo701.webshelf;
import java.io.IOException;
/** Only preference booleans, not current window brightness or active sessions. Absent legacy keys preserve local values. */
final class CodeDisplayBackupPolicy{
 static final String BRIGHT="loyaltyCodeBright",AWAKE="loyaltyCodeKeepAwake";
 static final String LOCAL_BRIGHT="code_bright",LOCAL_AWAKE="code_keep_awake";
 static Boolean read(boolean present,Object value)throws IOException{if(!present)return null;if(!(value instanceof Boolean))throw new IOException("invalid code preference");return (Boolean)value;}
 static boolean resolve(Boolean archived,boolean local){return archived==null?local:archived;}
}
