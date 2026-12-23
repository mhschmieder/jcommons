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
 * A generalization of the main versioning attributes of software products, with
 * helper methods that aggregate certain fields for common constructs such as
 * major.minor.revision and build-specific copyrights.
 * <p>
 * TODO: Read these from an application.properties file at application start?
 *
 * @param copyrightYear the most current product year covered by copyright
 * @param copyrightHolder the holder (owner) of the copyright for the product
 * @param vendorName optional name of vendor if part of product name; may not be
 *                   the same as the copyright holder's (product owner's) name
 * @param productBaseName the base name of the product across all variants
 * @param productAbbreviation optional abbreviated form of the product name
 * @param productVariant optional variant of the product, such as Free or Pro
 * @param protection optional protection filed for the product, such as (TM)
 * @param versionMajor the major version of the product release
 * @param versionMinor the minor version of the product release
 * @param revision the revision of the minor version of the product release
 * @param update optional character (a-z) for quick updates to a revision
 * @param buildId internal build ID used to isolate regressions and also useful
 *                to determine client/server and external API compatibilities
 * @param buildDate build date, not enforced to any specific format or locale
 * @param releaseDate release date, which may need setting at time of build for
 *                    QA testing cycles or to match a specific availability date
 */
public record ProductVersion( int copyrightYear,
                              String copyrightHolder,
                              String vendorName,
                              String productBaseName,
                              String productAbbreviation,
                              String productVariant,
                              String protection,
                              int versionMajor,
                              int versionMinor,
                              int revision,
                              char update,
                              long buildId,
                              String buildDate,
                              String releaseDate ) {
    /**
     * Returns an instance of {@code ProductVersion} minimally specified.
     * <p>
     * This constructor leaves out the optional fields and supplies default
     * parameters that effectively remove them from product versioning.
     * <p>
     * Rather than provide every possible combination of under-specified
     * constructors, clients should either mimic these default values in the
     * fully qualified constructor or devise a custom builder of their own.
     *
     * @param pCopyrightYear the most current product year covered by copyright
     * @param pCopyrightHolder the holder (owner) of the copyright
     * @param pProductBaseName the base name of the product across all variants
     * @param pVersionMajor the major version of the product release
     * @param pVersionMinor the minor version of the product release
     * @param pRevision the revision of the minor version of the product release
     * @param pBuildDate build date, not enforced to any specific format
     */
    public ProductVersion(  int pCopyrightYear,
                            String pCopyrightHolder,
                            String pProductBaseName,
                            int pVersionMajor,
                            int pVersionMinor,
                            int pRevision,
                            String pBuildDate ) {
        this( pCopyrightYear,
              pCopyrightHolder,
              "",
              pProductBaseName,
              "",
              "",
              "",
              pVersionMajor,
              pVersionMinor,
              pRevision,
              ' ',
              0L,
              pBuildDate,
              "" );
    }

    /**
     * Returns the full aggregated parts of the product copyright as a string.
     *
     * @return the full aggregated parts of the product copyright as a string
     */
    public String getCopyright() {
        if ( copyrightHolder.trim().isEmpty() ) {
            return "";
        }

        final StringBuilder copyright = new StringBuilder();
        copyright.append( "Copyright (c)" );
        copyright.append( " " );
        copyright.append( copyrightYear );
        copyright.append( " " );
        copyright.append( copyrightHolder );
        return copyright.toString().trim();
    }

    /**
     * Returns the full aggregated parts of the vendor name, product name,
     * protection and version as a string.
     * <p>
     * If an abbreviated form was provided (sometimes this is an acronym), it is
     * used in place of the base product name.
     *
     * @return the full aggregated parts of the vendor name, product name,
     * protection and version as a string
     */
    public String getFullVendorProductReleaseProtectedName() {
        final String productReleaseProtectedName
                = getProductReleaseProtectedName();
        if ( productReleaseProtectedName.trim().isEmpty() ) {
            return "";
        }

        final StringBuilder fullVendorProductReleaseProtectedName
                = new StringBuilder();
        if ( !vendorName.trim().isEmpty() ) {
            fullVendorProductReleaseProtectedName.append( vendorName.trim() );
            fullVendorProductReleaseProtectedName.append( " " );
        }
        fullVendorProductReleaseProtectedName.append(
                productReleaseProtectedName );

        return fullVendorProductReleaseProtectedName.toString().trim();
    }

    /**
     * Returns the full aggregated parts of the product name, protection and
     * version as a string.
     * <p>
     * If an abbreviated form was provided (sometimes this is an acronym), it is
     * used in place of the base product name.
     *
     * @return the full aggregated parts of the product name, protection and
     * version as a string
     */
    public String getProductReleaseProtectedName() {
        final String productProtectedName = getProductProtectedName();
        if ( productProtectedName.trim().isEmpty() ) {
            return "";
        }

        return productProtectedName + " " + getVersion();
    }

    /**
     * Returns the full aggregated parts of the product name and protection as a
     * string.
     * <p>
     * If an abbreviated form was provided (sometimes this is an acronym), it is
     * used in place of the base product name.
     *
     * @return the full aggregated parts of the product name and protection as a
     * string
     */
    public String getProductProtectedName() {
        final String productName = getProductName();
        if ( productName.trim().isEmpty() ) {
            return "";
        }

        final StringBuilder productProtectedName
                = new StringBuilder( productName );
        if ( !protection.trim().isEmpty() ) {
            productProtectedName.append( " " );
            productProtectedName.append( protection );
        }

        return productProtectedName.toString().trim();
    }

    /**
     * Returns the full aggregated parts of the product name and version as a
     * string.
     * <p>
     * If an abbreviated form was provided (sometimes this is an acronym), it is
     * used in place of the base product name.
     *
     * @return the full aggregated parts of the product name and version as a
     * string
     */
    public String getProductReleaseName() {
        final String productName = getProductName();
        if ( productName.trim().isEmpty() ) {
            return "";
        }

        return productName + " " + getVersion();
    }

    /**
     * Returns the full aggregated parts of the product name as a string.
     * <p>
     * If an abbreviated form was provided (sometimes this is an acronym), it is
     * used in place of the base product name.
     *
     * @return the full aggregated parts of the product name as a string
     */
    public String getProductName() {
        if ( productBaseName.trim().isEmpty() ) {
            return "";
        }

        final StringBuilder productName = new StringBuilder();
        if ( productAbbreviation.trim().isEmpty() ) {
            productName.append( productBaseName );
        }
        else {
            productName.append( productAbbreviation );
        }
        if ( !productVariant.trim().isEmpty() ) {
            productName.append( " " );
            productName.append( productVariant );
        }

        return productName.toString().trim();
    }

    /**
     * Returns the full aggregated parts of the product version as a string.
     *
     * @return the full aggregated parts of the product version as a string
     */
    public String getVersion() {
        final StringBuilder version = new StringBuilder();
        version.append( versionMajor );
        version.append( "." );
        version.append( versionMinor );
        version.append( "." );
        version.append( revision );
        if ( update != ' ' ) {
            version.append( update );
        }

        return version.toString().trim();
    }

    /**
     * Returns the product date, which is the release date or the build date.
     * <p>
     * If the release date was not provided or is blank, return the build date.
     *
     * @return the product date, which is the release date or the build date
     */
    public String getProductDate() {
        return releaseDate.trim().isEmpty() ? buildDate : releaseDate;
    }
}
