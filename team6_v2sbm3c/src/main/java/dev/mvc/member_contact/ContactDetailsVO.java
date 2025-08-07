package dev.mvc.member_contact;

import lombok.Data;

@Data
public class ContactDetailsVO {
    private int contact_details_id;
    private String contact_details_title;
    private String contact_details_text_content;
    private String contact_details_file_name;
    private String contact_details_file_path;
    private String contact_details_image_prompt;
    private String contact_details_text_prompt;
    private String contact_details_preview_url;
    private String contact_details_rdate;
    private String contact_details_mdate;
    private String contact_details_tags;
}