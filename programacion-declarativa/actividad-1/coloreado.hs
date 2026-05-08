-- | 
-- Módulo para resolver el problema NP del coloreado de grafos (mapas)
-- utilizando programación funcional (Backtracking).

module Main where

-- ============================================================================
-- 1. DEFINICIÓN DEL DOMINIO (Tipos)
-- ============================================================================

-- | Representa una región del mapa
type Node = Int

-- | Representa un color asignado (del 1 al k)
type Color = Int

-- | Grafo representado como lista de adyacencia: [(Nodo, [Nodos Vecinos])]
type Graph = [(Node, [Node])]

-- | Una asignación parcial o total de colores a nodos
type Coloring = [(Node, Color)]

-- ============================================================================
-- 2. LÓGICA DE VALIDACIÓN (Reglas de Negocio)
-- ============================================================================

-- | Obtiene la lista de vecinos de un nodo dado en el grafo.
getNeighbors :: Graph -> Node -> [Node]
getNeighbors graph node =
    case lookup node graph of
        Just neighbors -> neighbors
        Nothing        -> []

-- | Verifica si es seguro asignar un color a un nodo dado la solución parcial actual.
-- Un color es seguro si ningún vecino previamente procesado tiene el mismo color.
isSafeColor :: Graph -> Node -> Color -> Coloring -> Bool
isSafeColor graph node candidateColor currentSolution =
    let neighbors = getNeighbors graph node
        -- Extraemos los colores de los vecinos que ya están en la solución parcial
        neighborColors = [ assignedColor | (n, assignedColor) <- currentSolution, n `elem` neighbors ]
    in candidateColor `notElem` neighborColors

-- ============================================================================
-- 3. ALGORITMO PRINCIPAL (Backtracking)
-- ============================================================================

-- | Encuentra todas las soluciones de coloreado posibles para un grafo dado con k colores.
solveGraphColoring :: Graph -> Int -> [Coloring]
solveGraphColoring graph k = backtrack nodes []
  where
    -- Lista de todos los nodos que necesitan ser coloreados
    nodes = map fst graph
    
    -- Función recursiva interna que implementa el backtracking funcional
    backtrack :: [Node] -> Coloring -> [Coloring]
    -- Caso base: Si no quedan nodos, devolvemos la solución acumulada (exitosa)
    backtrack [] currentSolution = [currentSolution]
    
    -- Caso recursivo: Evaluamos colores para el nodo actual y avanzamos
    backtrack (n:ns) currentSolution =
        [ finalSolution 
        | color <- [1..k]                                     -- Generación de candidatos (1 a k)
        , isSafeColor graph n color currentSolution           -- Filtro / Poda de ramas inválidas
        , finalSolution <- backtrack ns ((n, color) : currentSolution) -- Exploración recursiva
        ]

-- ============================================================================
-- 4. EJECUCIÓN (Punto de entrada y Pruebas)
-- ============================================================================

main :: IO ()
main = do
    -- Definimos el mapa de la Ilustración 1 (Andalucía) como un grafo.
    -- Nodos: 1:Huelva, 2:Sevilla, 3:Cádiz, 4:Córdoba, 5:Málaga, 6:Jaén, 7:Granada, 8:Almería
    let mapGraph :: Graph
        mapGraph = 
            [ (1, [2, 3])          -- Huelva conecta con Sevilla, Cádiz
            , (2, [1, 3, 4, 5])    -- Sevilla conecta con Huelva, Cádiz, Córdoba, Málaga
            , (3, [1, 2, 5])       -- Cádiz conecta con Huelva, Sevilla, Málaga
            , (4, [2, 5, 6, 7])    -- Córdoba conecta con Sevilla, Málaga, Jaén, Granada
            , (5, [2, 3, 4, 7])    -- Málaga conecta con Sevilla, Cádiz, Córdoba, Granada
            , (6, [4, 7, 8])       -- Jaén conecta con Córdoba, Granada, Almería
            , (7, [4, 5, 6, 8])    -- Granada conecta con Córdoba, Málaga, Jaén, Almería
            , (8, [6, 7])          -- Almería conecta con Jaén, Granada
            ]
            
    -- Definimos k (número de colores máximos a usar)
    let kColors = 3
    
    putStrLn "--------------------------------------------------------"
    putStrLn $ "Resolviendo coloreado de mapa con " ++ show kColors ++ " colores permitidos."
    putStrLn "--------------------------------------------------------"
    
    -- Ejecutamos la búsqueda
    let solutions = solveGraphColoring mapGraph kColors
    
    -- Manejo de salida en base a si se encontraron resultados
    if null solutions
        then putStrLn "No existe ninguna solución válida con esa cantidad de colores."
        else do
            putStrLn $ "¡Éxito! Se encontraron " ++ show (length solutions) ++ " soluciones válidas."
            putStrLn "Mostrando la primera solución de asignación (Nodo, Color):"
            print $ head solutions
            putStrLn "--------------------------------------------------------"