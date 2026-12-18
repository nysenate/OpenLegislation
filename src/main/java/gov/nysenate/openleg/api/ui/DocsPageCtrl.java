package gov.nysenate.openleg.api.ui;

import gov.nysenate.openleg.api.response.BaseResponse;
import gov.nysenate.openleg.api.response.error.ErrorCode;
import gov.nysenate.openleg.api.response.error.ErrorResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.WebRequest;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@RequestMapping("/")
public class DocsPageCtrl {
    @RequestMapping({"docs", "docs/", "static/docs/html", "static/docs/html/"})
    public BaseResponse docs(WebRequest request, HttpServletResponse response) {
        try {
            response.sendRedirect(request.getContextPath() + "/static/docs/html/index.html");
            return null;
        }
        catch (IOException ex) {
            return new ErrorResponse(ErrorCode.UNKNOWN_ERROR);
        }
    }
}
