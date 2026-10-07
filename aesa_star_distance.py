import math
print("Bienvenido a la calculadora de distancias de estrellas")
print(r"""
                                                 __                             .___.__          __                              
_____    ____   ___________              _______/  |______ _______            __| _/|__| _______/  |______    ____   ____  ____  
\__  \ _/ __ \ /  ___/\__  \    ______  /  ___/\   __\__  \\_  __ \  ______  / __ | |  |/  ___/\   __\__  \  /    \_/ ___\/ __ \ 
 / __ \\  ___/ \___ \  / __ \_ /_____/  \___ \  |  |  / __ \|  | \/ /_____/ / /_/ | |  |\___ \  |  |  / __ \|   |  \  \__\  ___/ 
(____  /\___  >____  >(____  /         /____  > |__| (____  /__|            \____ | |__/____  > |__| (____  /___|  /\___  >___  >
     \/     \/     \/      \/               \/            \/                     \/         \/            \/     \/     \/    \/ 

""")
import math

RA_estrella1 = int(input("Ascensión Recta (α) de la estrella N°1: "))
DEC_estrella1 = int(input("Declinación (δ) de la estrella N°1: "))

RA_estrella2 = int(input("Ascensión Recta (α) de la estrella N°2: "))
DEC_estrella2 = int(input("Declinación (δ) de la estrella N°2: "))

RA_estrella1 = math.radians(RA_estrella1)
DEC_estrella1 = math.radians(DEC_estrella1)

RA_estrella2 = math.radians(RA_estrella2)
DEC_estrella2 = math.radians(DEC_estrella2)

Angulo = math.sin(DEC_estrella1) * math.sin(DEC_estrella2) + \
         math.cos(DEC_estrella1) * math.cos(DEC_estrella2) * \
         math.cos(RA_estrella1 - RA_estrella2)

Angulo = math.acos(Angulo)

Angulo = math.degrees(Angulo)

print("Separación angular:", Angulo,"°")
