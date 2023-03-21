###
# #%L
# Judo :: Tatami :: Ui2Client
# %%
# Copyright (C) 2018 - 2023 BlackBelt Technology
# %%
# This program and the accompanying materials are made available under the
# terms of the Eclipse Public License 2.0 which is available at
# http://www.eclipse.org/legal/epl-2.0.
# 
# This Source Code may also be made available under the following Secondary
# Licenses when the conditions for such availability set forth in the Eclipse
# Public License, v. 2.0 are satisfied: GNU General Public License, version 2
# with the GNU Classpath Exception which is
# available at https://www.gnu.org/software/classpath/license.html.
# 
# SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
# #L%
###
import urllib.request
import re

# This file extracts mandatory resources which otherwise would be fetched at runtime from the internet, and puts
# them in a designated folder. All of this is to support offline applications!

mainDartPath = './build/web/main.dart.js'
f = open(mainDartPath,'r')
mainDartData = f.read()
f.close()

m = re.search('https://unpkg.com/canvaskit-wasm@(.+?)/bin/canvaskit.js', mainDartData)
if m:
    version = m.group(1)

# Canvaskit
sourceRoot = f'https://unpkg.com/canvaskit-wasm@{version}/bin'
targetFolder = './build/web'

# Roboto
robotoFileName = 'KFOmCnqEu92Fr1Me5WZLCzYlKw.ttf'
robotoSource = f'https://fonts.gstatic.com/s/roboto/v20/{robotoFileName}'
robotoTarget = f'./build/web/assets/fonts/{robotoFileName}'

# Fetch sources
urllib.request.urlretrieve(f"{sourceRoot}/canvaskit.js", f"{targetFolder}/canvaskit.js")
urllib.request.urlretrieve(f"{sourceRoot}/canvaskit.wasm", f"{targetFolder}/canvaskit.wasm")
urllib.request.urlretrieve(robotoSource, robotoTarget)

# Replace references
newData = mainDartData.replace(sourceRoot, '.')
newData = newData.replace(robotoSource, f'./assets/fonts/{robotoFileName}')

# Write changes to disk
f = open(mainDartPath,'w')
f.write(newData)
f.close()
