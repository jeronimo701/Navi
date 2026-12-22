package ru.jeronimo701.webshelf;
import java.util.*;
/** Exact-origin, foreground, ordinary page sensor policy. No remembered grants. */
final class SitePermissions {
 static final int CAMERA=1,MIC=2,LOCATION=4;
 static final String VIDEO="android.webkit.resource.VIDEO_CAPTURE",AUDIO="android.webkit.resource.AUDIO_CAPTURE";
 static int resourceMask(String[] input){if(input==null||input.length<1||input.length>2)return 0;int mask=0;for(String r:input){int flag=VIDEO.equals(r)?CAMERA:AUDIO.equals(r)?MIC:0;if(flag==0||(mask&flag)!=0)return 0;mask|=flag;}return mask;}
 static boolean requested(int mask,boolean camera,boolean mic,boolean location){return mask>0&&(mask&~7)==0&&((mask&CAMERA)==0||camera)&&((mask&MIC)==0||mic)&&((mask&LOCATION)==0||location);}
 static boolean ordinary(String url){return Policies.validUrl(url)&&!Policies.authLike(url)&&!Policies.bankOrigin(url)&&!Policies.privateGmArea(url)&&!url.toLowerCase(Locale.ROOT).matches(".*(?:checkout|payment|pay-card|passwd|password|otp|captcha|credential|token|/cart|/auth|/bank).*");}
 static boolean eligible(String site,String current,String committed,String requested,boolean foreground,boolean login,boolean bank,boolean clean){String origin=Policies.origin(site);return foreground&&!login&&!bank&&!clean&&!origin.isEmpty()&&ordinary(site)&&ordinary(current)&&origin.equals(Policies.origin(current))&&origin.equals(Policies.origin(committed))&&origin.equals(Policies.origin(requested))&&Policies.validUrl(requested);}
 static String[] platform(int mask){List<String> r=new ArrayList<>();if((mask&CAMERA)!=0)r.add("android.permission.CAMERA");if((mask&MIC)!=0)r.add("android.permission.RECORD_AUDIO");if((mask&LOCATION)!=0){r.add("android.permission.ACCESS_COARSE_LOCATION");r.add("android.permission.ACCESS_FINE_LOCATION");}return r.toArray(new String[0]);}
 static boolean platformGranted(int mask,Set<String> granted){return ((mask&CAMERA)==0||granted.contains("android.permission.CAMERA"))&&((mask&MIC)==0||granted.contains("android.permission.RECORD_AUDIO"))&&((mask&LOCATION)==0||granted.contains("android.permission.ACCESS_COARSE_LOCATION")||granted.contains("android.permission.ACCESS_FINE_LOCATION"));}
 static String description(int mask){List<String> names=new ArrayList<>();if((mask&CAMERA)!=0)names.add("камера");if((mask&MIC)!=0)names.add("микрофон");if((mask&LOCATION)!=0)names.add("местоположение");return String.join(", ",names);}
}
