package br.com.beatconnect.config;

import br.com.beatconnect.model.*;
import br.com.beatconnect.security.AppUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewAdvice {
    @ModelAttribute("currentUser")
    public AppUserPrincipal currentUser(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof AppUserPrincipal principal) return principal;
        return null;
    }

    @ModelAttribute("licenseTypes")
    public LicenseType[] licenseTypes() { return LicenseType.values(); }

    @ModelAttribute("serviceCategories")
    public ServiceCategory[] serviceCategories() { return ServiceCategory.values(); }

    @ModelAttribute("contactStatuses")
    public ContactStatus[] contactStatuses() { return ContactStatus.values(); }

    @ModelAttribute("roles")
    public Role[] roles() { return Role.values(); }
}
