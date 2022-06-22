package hu.blackbelt.judo.tatami.ui2web.extensions

import static extension hu.blackbelt.judo.tatami.ui2web.extensions.StringExtension.*

import hu.blackbelt.judo.meta.ui.data.EnumerationType

class EnumerationTypeExtension {
	static def restParamName(EnumerationType enumerationType) {
        val packName = packageName(enumerationType.getName())
        var rawName = (packName === null ? "" : packName) + className(enumerationType.getName())

        return rawName.toFirstUpper.replaceAll("\\.", "")
    }
}
