package tech.digitalyogi.rag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SupportController {

    @GetMapping("/support/preview")
    Preview preview(){
        return new Preview("FIXTURE", "`Try a different charging cable");
    }
    record Preview(String mode, String answer){}
}
