package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.PackageServiceEx;
import com.remotiex.clinicos.service.ex.dto.PackageDtoEx;
import com.remotiex.clinicos.service.ex.dto.PackageMoveDtoEx;
import com.remotiex.clinicos.web.rest.ex.vm.MoveClinicsVM;
import com.remotiex.clinicos.web.rest.ex.vm.NewPackageVM;
import com.remotiex.clinicos.web.rest.ex.vm.PackageDraftVM;
import com.remotiex.clinicos.web.rest.ex.vm.PackageSaleVM;
import com.remotiex.clinicos.web.rest.ex.vm.PublishPackageVM;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The packages we sell. {@code SecurityConfigurationEx} lets the whole team look, and only admins change them. */
@RestController
@RequestMapping("/api/admin/ex/packages")
public class AdminPackageResourceEx {

    private final PackageServiceEx packages;

    public AdminPackageResourceEx(PackageServiceEx packages) {
        this.packages = packages;
    }

    @GetMapping
    public List<PackageDtoEx> list() {
        return packages.list();
    }

    @PostMapping
    public PackageDtoEx create(@Valid @RequestBody NewPackageVM vm) {
        return packages.create(vm);
    }

    @GetMapping("/{packageId}")
    public PackageDtoEx get(@PathVariable Long packageId) {
        return packages.get(packageId);
    }

    @PutMapping("/{packageId}/draft")
    public PackageDtoEx saveDraft(@PathVariable Long packageId, @Valid @RequestBody PackageDraftVM vm) {
        return packages.saveDraft(packageId, vm);
    }

    @DeleteMapping("/{packageId}/draft")
    public PackageDtoEx deleteDraft(@PathVariable Long packageId, @RequestParam Integer revision) {
        return packages.deleteDraft(packageId, revision);
    }

    @PostMapping("/{packageId}/publish")
    public PackageDtoEx publish(@PathVariable Long packageId, @Valid @RequestBody PublishPackageVM vm) {
        return packages.publish(packageId, vm);
    }

    @PostMapping("/{packageId}/withdraw")
    public PackageDtoEx withdraw(@PathVariable Long packageId) {
        return packages.withdraw(packageId);
    }

    @PutMapping("/{packageId}/sale")
    public PackageDtoEx setOnSale(@PathVariable Long packageId, @Valid @RequestBody PackageSaleVM vm) {
        return packages.setOnSale(packageId, vm);
    }

    @GetMapping("/{packageId}/moves")
    public List<PackageMoveDtoEx> moves(@PathVariable Long packageId) {
        return packages.moves(packageId);
    }

    @PostMapping("/{packageId}/moves")
    public List<PackageMoveDtoEx> move(@PathVariable Long packageId, @Valid @RequestBody MoveClinicsVM vm) {
        return packages.move(packageId, vm);
    }

    @DeleteMapping("/{packageId}/moves/{clinicId}")
    public List<PackageMoveDtoEx> cancelMove(@PathVariable Long packageId, @PathVariable Long clinicId) {
        return packages.cancelMove(packageId, clinicId);
    }
}
