package com.deeplove.neighborhelp.divisionService;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import com.ruoyi.common.security.annotation.EnableCustomConfig;
//import com.ruoyi.common.security.annotation.EnableRyFeignClients;

/**
 * 系统模块
 * 
 * @author ruoyi
 */
//@EnableCustomConfig
//@EnableRyFeignClients
@SpringBootApplication
@MapperScan("com.deeplove.neighborhelp.divisionService.mapper")
public class DivisionServiceApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(DivisionServiceApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  分账模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " .-------.       ____     __        \n" +
                " |  _ _   \\      \\   \\   /  /    \n" +
                " | ( ' )  |       \\  _. /  '       \n" +
                " |(_ o _) /        _( )_ .'         \n" +
                " | (_,_).' __  ___(_ o _)'          \n" +
                " |  |\\ \\  |  ||   |(_,_)'         \n" +
                " |  | \\ `'   /|   `-'  /           \n" +
                " |  |  \\    /  \\      /           \n" +
                " ''-'   `'-'    `-..-'              ");
    }
}
