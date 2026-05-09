package com.samwel.srlis.workflow.service;

import com.samwel.srlis.workflow.entity.Application;
import com.samwel.srlis.workflow.entity.Attachment;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface AttachmentService {
    Attachment saveFile(MultipartFile file, String fieldName, Application application) throws IOException;
}
