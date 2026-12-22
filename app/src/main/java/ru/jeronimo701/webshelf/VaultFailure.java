package ru.jeronimo701.webshelf;
import java.io.IOException;
import java.security.*;
/** Stable non-sensitive error categories. No exception details, alias, site, username, password or ciphertext in UI/logs. */
final class VaultFailure extends Exception {
 enum Stage {
  INPUT("V01","Проверьте логин, пароль или номер телефона."),
  AUTH("V02","Подтвердите блокировку устройства. Если выбрана дополнительная защита, нужен ПИН, пароль или биометрия."),
  RECORD("V03","Формат сохранённых данных или хранилища повреждён. Не удаляйте старые данные."),
  KEY_CREATE("V04","Android не смог создать защищённый ключ. Разблокируйте устройство и повторите."),
  CRYPTO("V05","Не удалось зашифровать данные защищённым ключом Android."),
  STORAGE("V06","Не удалось записать данные в хранилище. Проверьте свободное место и повторите."),
  VERIFY("V07","Не удалось подтвердить запись. Проверьте сохранённые данные перед повтором."),
  KEY_READ("V08","Ключ сохранённых данных недоступен. Не удаляйте их."),
  READ_CRYPTO("V09","Не удалось расшифровать сохранённые данные. Не удаляйте их."),
  INTERNAL("V10","Операция недоступна. Повторите попытку.");
  final String code,message;Stage(String code,String message){this.code=code;this.message=message;}
 }
 final Stage stage;
 private VaultFailure(Stage stage){super(stage.code);this.stage=stage;}
 static VaultFailure at(Stage stage,Throwable t){
  if(t instanceof VaultFailure)return (VaultFailure)t;
  for(Throwable e=t;e!=null;){String name=e.getClass().getSimpleName();if("UserNotAuthenticatedException".equals(name))return new VaultFailure(Stage.AUTH);
   if("KeyPermanentlyInvalidatedException".equals(name)||"UnrecoverableKeyException".equals(name))return new VaultFailure(Stage.KEY_READ);
   Throwable next=e.getCause();if(next==e)break;e=next;}
  return new VaultFailure(stage);
 }
 static String message(Throwable e,Stage fallback){VaultFailure f=at(fallback,e);return f.stage.message+" ("+f.stage.code+")";}
}
