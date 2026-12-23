/*
 * MIT License
 *
 * Copyright (c) 2020, 2027 Mark Schmieder. All rights reserved.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * This file is part of the jcommons Library
 *
 * You should have received a copy of the MIT License along with the jcommons
 * Library. If not, see <https://opensource.org/licenses/MIT>.
 *
 * Project: https://github.com/mhschmieder/jcommons
 */
package com.mhschmieder.jcommons.branding;

/**
 * A cache of product branding terms that are already in the form most likely to
 * be needed in an application for GUI labels and file export origin tracking.
 * <p>
 * It is generally advisable to make a singleton {@link ProductVersion} instance
 * and then use it at application startup time to feed these derived terms.
 * <p>
 * Although this record provides nothing additional to {@link ProductVersion}
 * functionality-wise, it is helpful to cache logically collated strings that
 * will always be the same each time their builders are called anyway.
 * <p>
 * Additionally, this record allows for different terminology in outward
 * branding than what is used for internal tracking and maintenance.
 *
 * @param copyright the full copyright string: copyright, year, copyright holder
 * @param fullVendorProductReleaseProtectedName the full release name of the
 *                                              product, headed by the vendor
 *                                              name and followed by protection
 *                                              clauses such as "(TM)"
 * @param productReleaseProtectedName the released name of the product,
 *                                    including version and optional protection
 * @param productProtectedName the basic product name (possibly abbreviated),
 *                             including optional protection
 * @param productReleaseName the released name of the product, including version
 * @param productName the basic product name (possibly abbreviated) and variant
 * @param version the full versioning string (major.minor.revision+update)
 * @param productDate product date; either the release date or the build date
 */
public record ProductBranding( String copyright,
                               String fullVendorProductReleaseProtectedName,
                               String productReleaseProtectedName,
                               String productProtectedName,
                               String productReleaseName,
                               String productName,
                               String version,
                               String productDate ) {

    /**
     * Default blanker constructor, to discourage null references.
     */
    public ProductBranding() {
        this( "",
              "",
              "",
              "",
              "",
              "",
              "",
              "" );
    }

    /**
     * Cross-constructor from {@link ProductVersion}.
     *
     * @param pProductVersion the {@link ProductVersion} to use for compositing
     *                        values into the forms cached in this record
     */
    public ProductBranding( final ProductVersion pProductVersion ) {
        this( pProductVersion.getCopyright(),
              pProductVersion.getFullVendorProductReleaseProtectedName(),
              pProductVersion.getProductReleaseProtectedName(),
              pProductVersion.getProductProtectedName(),
              pProductVersion.getProductReleaseName(),
              pProductVersion.getProductName(),
              pProductVersion.getVersion(),
              pProductVersion.getProductDate() );
    }
}
