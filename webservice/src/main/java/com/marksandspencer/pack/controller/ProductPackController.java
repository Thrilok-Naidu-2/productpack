package com.marksandspencer.pack.controller;


import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.domain.enums.TradeItemFormat;
import com.marksandspencer.pack.domain.wrappers.request.ProductPackIdsWrapper;
import com.marksandspencer.pack.domain.wrappers.response.ProductPackList;
import com.marksandspencer.pack.domain.wrappers.response.ProductPackLists;
import com.marksandspencer.pack.domain.wrappers.response.ProductPacksList;
import com.marksandspencer.pack.service.ProductPackService;
import com.marksandspencer.pack.validation.ValidationService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/packs/", produces = {"application/json"})
public class ProductPackController {
    private final ProductPackService productPackService;

    private ValidationService productPackServiceValidation;

    private static final String RAML_REQUEST_PATH = "/contract/raml/requests";

    private static final String REQUEST_VALIDATION_SCHEMA = RAML_REQUEST_PATH + "/requests-product-pack.schema.json";

    public ProductPackController(ProductPackService productPackService, ValidationService productPackServiceValidation) {
        this.productPackService = productPackService;
        this.productPackServiceValidation = productPackServiceValidation;
    }
    /**
     * Get Product packs based on productId.
     *
     * @param productId
     *         is a pack identifier.
     */

    @Operation(summary = "This will return productPack details of a Product searching by productId. ")
    @RequestMapping(value = "/v1/details", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPacksList> getPacksByProductId(@RequestParam(value = "productId") final String productId) {
        return new ResponseEntity<>(new ProductPacksList(productPackService.getPacksByProductId(productId)), HttpStatus.OK);
    }
    /**
     * Get Product pack based on packId.
     *
     * @PathParam packId is a pack identifier.
     */

    @Operation(summary = "This will return productPacks searching by packId. ")
    @RequestMapping(value = "/v1/id/{packId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<ProductPack> getPackByPackId(@PathVariable("packId") final String packId) {
        ProductPack productPack = productPackService.getPackByPackID(packId);
        return new ResponseEntity<>(productPack, HttpStatus.OK);
    }
    /**
     * Get Product Listing.
     *
     * @return {@link ProductPackList}
     */

    @Operation(summary = "This will return a list of all the productPacks with some key attributes. ")
    @RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = "application/json")
    @ApiImplicitParams ({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<ProductPackList> getAllProductPacks(final Pageable pageable,
                                                              @RequestParam(value = "updatedFromDate", required = false) final String updatedFromDate,
                                                              @RequestParam(value = "updatedToDate", required = false) final String updatedToDate,
                                                              @Parameter(description = "Available values : ClothingAndHome,Foods,Outlet")@RequestParam(value = "assortmentListType", required = false) final String assortmentListType
    ) {
        return new ResponseEntity<>(new ProductPackList((PageImpl<ProductPack>) productPackService.getProductPacksListing(pageable, updatedFromDate, updatedToDate, assortmentListType)), HttpStatus.OK);
    }

    @Operation(summary = "This will return productPack details for each productId submitted. ")
    @PostMapping(value = "/v1/ids", produces = "application/json")
    public ResponseEntity<ProductPackLists> getPacksByProductIds(@Valid @RequestBody final ProductPackIdsWrapper productIds, final @RequestParam(required = false, value = "tradeItemFormat") TradeItemFormat tradeItemFormat) {
        productPackServiceValidation.validateJsonRequest(productIds, REQUEST_VALIDATION_SCHEMA);
        return new ResponseEntity<>(new ProductPackLists(productPackService.getPacksByProductIds(productIds.getProductIds(), tradeItemFormat)), HttpStatus.OK);
    }
}