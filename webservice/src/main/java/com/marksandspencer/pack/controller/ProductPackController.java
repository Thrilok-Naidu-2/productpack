package com.marksandspencer.pack.controller;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.wrappers.response.ProductPacksList;
import com.marksandspencer.pack.service.ProductPackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/packs/", produces = {"application/json"})
public class ProductPackController {

    private final ProductPackService productPackService;

    public ProductPackController(ProductPackService productPackService) {
        this.productPackService = productPackService;
    }


    /**
     * Get Product packs based on productId.
     *
     * @param productId is a pack identifier.
     */

    @RequestMapping(value = "/v1/details", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPacksList> getPacksByProductId(@RequestParam(value = "productId") final String productId) {

        return new ResponseEntity(new ProductPacksList(productPackService.getPacksByProductId(productId)), HttpStatus.OK);
    }

    /**
     * Get Product pack based on packId.
     *
     * @PathParam packId is a pack identifier.
     */
    @RequestMapping(value = "/v1/id/{packId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPack> getPackByPackId(@PathVariable("packId") final String packId) {
        ProductPack productPack = productPackService.getPackByPackID(packId);
        return new ResponseEntity(productPack, HttpStatus.OK);
    }
}
