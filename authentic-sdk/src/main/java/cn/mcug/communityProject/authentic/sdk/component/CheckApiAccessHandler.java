package cn.mcug.communityProject.authentic.sdk.component;

import cn.dev33.satoken.annotation.handler.SaAnnotationHandlerInterface;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.temp.SaTempUtil;
import cn.mcug.communityProject.authentic.sdk.annotation.CheckApiAccess;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

@Component
public class CheckApiAccessHandler implements SaAnnotationHandlerInterface {
    @Override
    public Class<CheckApiAccess> getHandlerAnnotationClass() {
        return CheckApiAccess.class;
    }

    @Override
    public void checkMethod(Annotation annotation, Method method) {
        String apiAccess = ((CheckApiAccess) annotation).apiAccess();
        String requestToken = SaHolder.getRequest().getParamNotNull("token");
        String tokenValue = SaTempUtil.parseToken(requestToken, String.class);
        if (SaTempUtil.getTimeout(requestToken) < 0) {
            throw new RuntimeException("token已过期");
        }
        if (!apiAccess.equals(tokenValue)) {
            throw new RuntimeException("token无效");
        }
    }
}
