package org.example.constants;

public class SystemConstants
{
    /**
     *  文章是草稿
     */
    //常量类，代码中不使用字面变量，方便后期维护，使用如SystemConstants.ARTICLE_STATUS_DRAFT
    public static final int ARTICLE_STATUS_DRAFT = 1;
    /**
     *  文章是正常分布状态
     */
    public static final int ARTICLE_STATUS_NORMAL = 0;
    //目录正常使用
    public static final String Category_STATUS_NORMAL = "0";
    //目录禁用
    public static final String Category_STATUS_DISABLE = "1";

    //link的状态

    public static final String Link_tongguo= "0";
    public static final String Link_weitongguo= "1";
    public static final String Link_weishenhe= "2";

    public static final String comment_root_id= "-1";


    public static final String  LINK_COMMENT = "1";
    public static final String  ARTICLE_COMMENT = "0";
}